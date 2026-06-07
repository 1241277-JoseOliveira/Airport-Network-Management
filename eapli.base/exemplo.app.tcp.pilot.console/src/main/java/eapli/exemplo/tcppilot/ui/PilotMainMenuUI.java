package eapli.exemplo.tcppilot.ui;

import eapli.exemplo.tcppilot.session.TcpClientSession;
import eapli.exemplo.tcpserver.protocol.TcpRequest;
import eapli.exemplo.tcpserver.protocol.TcpResponse;

import java.io.IOException;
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
        System.out.println("  " + OPT_CREATE_FLIGHT_PLAN_FILE + ". Create Flight Plan From File");
        System.out.println("  " + OPT_INSERT_WEATHER          + ". Insert Weather Data");
        System.out.println("  " + OPT_VALIDATE_FLIGHT_PLAN    + ". Test/Validate Flight Plan");
        System.out.println(SEPARATOR);
        System.out.println("  " + OPT_LOGOUT                  + ". Logout");
        System.out.println(SEPARATOR);
        System.out.print("Option: ");
    }

    private void doCreateFlightPlan() {
        System.out.print("Enter flight plan details (e.g., origin, destination, etc.): ");
        final String details = scanner.nextLine().trim();

        if (details.isBlank()) {
            System.out.println("[!] Details cannot be empty.");
            return;
        }

        final String json = buildJson("CREATE_FLIGHT_PLAN", "{\"details\":\"" + escape(details) + "\"}");
        sendAndPrintResponse(json);
    }

    private void doCreateFlightPlanFile() {
        System.out.print("Enter flight plan file path: ");
        final String filePath = scanner.nextLine().trim();

        if (filePath.isBlank()) {
            System.out.println("[!] File path cannot be empty.");
            return;
        }

        final String json = buildJson("CREATE_FLIGHT_PLAN_FILE", "{\"filePath\":\"" + escape(filePath) + "\"}");
        sendAndPrintResponse(json);
    }

    private void doInsertWeather() {
        System.out.print("Enter weather data: ");
        final String weatherData = scanner.nextLine().trim();

        if (weatherData.isBlank()) {
            System.out.println("[!] Weather data cannot be empty.");
            return;
        }

        final String json = buildJson("INSERT_WEATHER", "{\"weatherData\":\"" + escape(weatherData) + "\"}");
        sendAndPrintResponse(json);
    }

    private void doValidateFlightPlan() {
        System.out.print("Enter flight plan ID to validate: ");
        final String flightPlanId = scanner.nextLine().trim();

        if (flightPlanId.isBlank()) {
            System.out.println("[!] Flight plan ID cannot be empty.");
            return;
        }

        final String json = buildJson("VALIDATE_FLIGHT_PLAN", "{\"flightPlanId\":\"" + escape(flightPlanId) + "\"}");
        sendAndPrintResponse(json);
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

    private void sendAndPrintResponse(final String json) {
        try {
            final TcpRequest request = TcpRequest.fromJson(json);
            final TcpResponse resp = session.connection().send(request);

            if ("OK".equals(resp.status())) {
                System.out.println("[OK] " + resp.message());
            } else if ("UNAUTHORIZED".equals(resp.status())) {
                System.out.println("[ACCESS DENIED] " + resp.message());
            } else {
                System.out.println("[ERROR] " + resp.message());
            }
        } catch (final IOException e) {
            System.out.println("[ERROR] Network error: " + e.getMessage());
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
