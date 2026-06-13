package eapli.exemplo.tcppilot.ui;

import com.fasterxml.jackson.databind.JsonNode;
import eapli.exemplo.tcppilot.session.TcpClientSession;
import eapli.exemplo.tcpserver.protocol.TcpRequest;
import eapli.exemplo.tcpserver.protocol.TcpResponse;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

/**
 * Main menu for the Pilot remote client.
 */
public class PilotMainMenuUI {

    private static final String SEPARATOR  = "=============================================";

    private static final int OPT_CREATE_FLIGHT_PLAN      = 1;
    private static final int OPT_CREATE_FLIGHT_PLAN_FILE = 2;
    private static final int OPT_INSERT_WEATHER          = 3;
    private static final int OPT_VALIDATE_FLIGHT_PLAN    = 4;
    private static final int OPT_CONSULT_WEATHER         = 5;
    private static final int OPT_LOGOUT                  = 0;

    private final TcpClientSession session;
    private final Scanner scanner;

    public PilotMainMenuUI(final TcpClientSession session) {
        this.session = session;
        this.scanner = new Scanner(System.in);
    }

    public void mainLoop() {
        boolean running = true;
        while (running && session.isAuthenticated()) {
            printMenu();
            final int choice = readInt();
            running = switch (choice) {
                case OPT_CREATE_FLIGHT_PLAN      -> { doCreateFlightPlan();      yield true; }
                case OPT_CREATE_FLIGHT_PLAN_FILE -> { doCreateFlightPlanFile();  yield true; }
                case OPT_INSERT_WEATHER          -> { doInsertWeather();         yield true; }
                case OPT_VALIDATE_FLIGHT_PLAN    -> { doValidateFlightPlan();    yield true; }
                case OPT_CONSULT_WEATHER         -> { doConsultWeatherData();    yield true; }
                case OPT_LOGOUT                  -> { doLogout();                yield false; }
                default -> {
                    System.out.println("[!] Invalid option. Please try again.");
                    yield true;
                }
            };
        }
    }

    private void printMenu() {
        System.out.println("\n" + SEPARATOR);
        System.out.println("  Pilot — Remote Menu");
        System.out.println(SEPARATOR);
        System.out.println("  " + OPT_CREATE_FLIGHT_PLAN      + ". Create Flight Plan");
        System.out.println("  " + OPT_CREATE_FLIGHT_PLAN_FILE + ". Import Flight Plan (US81)");
        System.out.println("  " + OPT_INSERT_WEATHER          + ". Insert Flight Weather Data in a Flight Plan");
        System.out.println("  " + OPT_VALIDATE_FLIGHT_PLAN    + ". Validate/Simulate flight plan (US085)");
        System.out.println("  " + OPT_CONSULT_WEATHER         + ". Consult Weather Data (US043)");
        System.out.println(SEPARATOR);
        System.out.println("  " + OPT_LOGOUT                  + ". Logout");
        System.out.println(SEPARATOR);
        System.out.print("Option: ");
    }

    private void doCreateFlightPlan() {
        new CreateFlightPlanRemoteUI(session).show();
    }

    private void doCreateFlightPlanFile() {
        System.out.println("\n=== Importar Plano de Voo (DSL) ===");
        System.out.print("Caminho absoluto para o ficheiro DSL: ");
        final String filePath = scanner.nextLine().trim();

        if (filePath.isBlank()) {
            System.out.println("[!] O caminho do ficheiro não pode estar vazio.");
            return;
        }

        System.out.print("Matrícula da Aeronave (ex: CS-TPA) [Opcional]: ");
        final String aircraft = scanner.nextLine().trim();

        String dataJson;
        if (aircraft.isBlank()) {
            dataJson = "{\"filePath\":\"" + escape(filePath) + "\"}";
        } else {
            dataJson = "{\"filePath\":\"" + escape(filePath) + "\",\"aircraftRegistration\":\"" + escape(aircraft) + "\"}";
        }

        final String json = buildJson("CREATE_FLIGHT_PLAN_FILE", dataJson);
        System.out.println("\nA iniciar a análise léxica, sintática e semântica no servidor...");
        sendAndPrintResponse(json);
    }

    private void doInsertWeather() {
        System.out.println("\nFetching available Flight Plans from server...");
        final String listJson = buildJson("LIST_FLIGHT_PLANS", "{\"filter\":\"ALL_ELIGIBLE\"}");
        TcpResponse listResp = sendRequest(listJson);
        
        if (listResp == null || !"OK".equals(listResp.status())) {
            System.out.println("Failed to fetch flight plans: " + (listResp != null ? listResp.message() : "Network error"));
            return;
        }

        JsonNode plans = listResp.data().path("plans");
        if (!plans.isArray() || plans.size() == 0) {
            System.out.println("There are no available Flight Plans (DRAFT or VALIDATED).");
            return;
        }

        System.out.println("\n=== Available Flight Plans ===");
        for (int i = 0; i < plans.size(); i++) {
            JsonNode p = plans.get(i);
            System.out.printf("%d. FlightPlan [designator=%s, status=%s]\n", (i + 1), p.path("designator").asText(), p.path("status").asText());
        }

        int choice = -1;
        do {
            System.out.print("\nSelect the Flight Plan number (1-" + plans.size() + "): ");
            choice = readInt();
            if (choice < 1 || choice > plans.size()) {
                System.out.println("Invalid selection. Please enter a number between 1 and " + plans.size() + ".");
            }
        } while (choice < 1 || choice > plans.size());

        String selectedDesignator = plans.get(choice - 1).path("designator").asText();
        System.out.println("\nApplying weather data to: " + selectedDesignator);

        final String json = buildJson("INSERT_WEATHER", "{\"weatherData\":\"" + escape(selectedDesignator) + "\"}");
        sendAndPrintResponse(json);
    }

    private void doValidateFlightPlan() {
        System.out.println("\n== Validate Flight Plan ==\n");
        System.out.println("Fetching DRAFT Flight Plans from server...");
        
        final String listJson = buildJson("LIST_FLIGHT_PLANS", "{\"filter\":\"DRAFT\"}");
        TcpResponse listResp = sendRequest(listJson);
        
        if (listResp == null || !"OK".equals(listResp.status())) {
            System.out.println("Failed to fetch DRAFT flight plans: " + (listResp != null ? listResp.message() : "Network error"));
            return;
        }

        JsonNode plans = listResp.data().path("plans");
        if (!plans.isArray() || plans.size() == 0) {
            System.out.println("No DRAFT flight plans found.");
            return;
        }

        System.out.println("Your DRAFT flight plans:");
        for (int i = 0; i < plans.size(); i++) {
            JsonNode p = plans.get(i);
            System.out.printf("%d. %s — %s → %s — %s\n", (i + 1), p.path("designator").asText(), p.path("from").asText(), p.path("to").asText(), p.path("date").asText());
        }

        System.out.print("\nSelect flight plan (0 to cancel): ");
        int choice = readInt();
        if (choice == 0) return;

        if (choice < 1 || choice > plans.size()) {
            System.out.println("Invalid selection.");
            return;
        }

        String selectedDesignator = plans.get(choice - 1).path("designator").asText();
        System.out.println("\nRunning simulation... please wait.\n");

        final String json = buildJson("VALIDATE_FLIGHT_PLAN", "{\"flightPlanId\":\"" + escape(selectedDesignator) + "\"}");
        
        TcpResponse resp = sendRequest(json);
        if (resp == null) return;

        if ("OK".equals(resp.status())) {
            System.out.println(resp.message());
            System.out.println("Flight plan " + selectedDesignator + " is now VALIDATED.");
        } else {
            System.out.println(resp.message());
            System.out.println("Flight plan remains in DRAFT status.");
            System.out.println("Review the simulation report for details.");
        }
    }

    private void doConsultWeatherData() {
        System.out.println("=== Consult Weather Data ===");
        System.out.println("Fetching Air Control Areas from server...");

        final String listJson = buildJson("LIST_AIR_CONTROL_AREAS", null);
        TcpResponse listResp = sendRequest(listJson);
        
        if (listResp == null || !"OK".equals(listResp.status())) {
            System.out.println("Failed to fetch Air Control Areas: " + (listResp != null ? listResp.message() : "Network error"));
            return;
        }

        JsonNode areas = listResp.data().path("areas");
        if (!areas.isArray() || areas.size() == 0) {
            System.out.println("No Air Control Areas registered in the system.");
            return;
        }

        System.out.println("\nAvailable Air Control Areas:");
        for (int i = 0; i < areas.size(); i++) {
            System.out.println((i + 1) + ". " + areas.get(i).asText());
        }

        System.out.print("\nSelect an Air Control Area (or 0 to cancel): ");
        int choice = readInt();
        if (choice == 0) {
            System.out.println("Operation cancelled.");
            return;
        }
        if (choice < 1 || choice > areas.size()) {
            System.out.println("Invalid option.");
            return;
        }

        String selectedArea = areas.get(choice - 1).asText();

        LocalDate referenceDate = null;
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        while (referenceDate == null) {
            System.out.print("Reference date (yyyy-MM-dd): ");
            final String dateStr = scanner.nextLine().trim();
            try {
                referenceDate = LocalDate.parse(dateStr, dateFormatter);
            } catch (DateTimeParseException e) {
                System.out.println("Invalid date format. Please use yyyy-MM-dd (e.g. 2026-06-22).");
            }
        }

        final String json = buildJson("CONSULT_WEATHER", "{\"areaCode\":\"" + escape(selectedArea) + "\",\"referenceDate\":\"" + referenceDate.toString() + "\"}");
        TcpResponse resp = sendRequest(json);

        if (resp == null) return;

        if ("OK".equals(resp.status())) {
            JsonNode weatherList = resp.data().path("weather");
            if (!weatherList.isArray() || weatherList.size() == 0) {
                System.out.println("\nNo weather data found for area '" + selectedArea + "' on " + referenceDate + ".");
            } else {
                System.out.println("\nWeather data for area '" + selectedArea + "' on " + referenceDate + ":");
                System.out.println("────────────────────────────────────────────────────────────");
                for (JsonNode wNode : weatherList) {
                    System.out.println("Source     : " + wNode.path("source").asText());
                    System.out.println("Date       : " + wNode.path("referenceDate").asText());
                    JsonNode conds = wNode.path("conditions");
                    System.out.println("Conditions : " + conds.size() + " record(s)");
                    for (JsonNode c : conds) {
                        System.out.println("  - " + c.asText());
                    }
                    System.out.println("────────────────────────────────────────────────────────────");
                }
            }
        } else {
            System.out.println("\nERROR: " + resp.message());
        }
    }

    private void doLogout() {
        System.out.println("\nLogging out…");
        final TcpResponse resp = session.logout();
        System.out.println("[" + resp.status() + "] " + resp.message());
    }

    private String buildJson(final String action, final String dataJson) {
        final String token = session.token();
        final String data  = (dataJson == null) ? "null" : dataJson;
        return String.format("{\"action\":\"%s\",\"token\":\"%s\",\"data\":%s}",
                action, token, data);
    }

    private TcpResponse sendRequest(final String json) {
        try {
            final TcpRequest request = TcpRequest.fromJson(json);
            return session.connection().send(request);
        } catch (final IOException e) {
            System.out.println("[ERROR] Network error: " + e.getMessage());
            return null;
        }
    }

    private void sendAndPrintResponse(final String json) {
        TcpResponse resp = sendRequest(json);
        if (resp == null) return;
        
        if ("OK".equals(resp.status())) {
            System.out.println("[OK] " + resp.message());
        } else if ("UNAUTHORIZED".equals(resp.status())) {
            System.out.println("[ACCESS DENIED] " + resp.message());
        } else {
            System.out.println("[ERROR] " + resp.message());
        }
    }

    private int readInt() {
        try {
            return Integer.parseInt(scanner.nextLine().trim());
        } catch (final NumberFormatException e) {
            return -1;
        }
    }

    private static String escape(final String value) {
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
