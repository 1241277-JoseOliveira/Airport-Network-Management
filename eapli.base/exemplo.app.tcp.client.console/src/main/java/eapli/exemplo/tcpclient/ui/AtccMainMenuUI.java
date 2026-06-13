package eapli.exemplo.tcpclient.ui;

import com.fasterxml.jackson.databind.JsonNode;
import eapli.exemplo.tcpclient.session.TcpClientSession;
import eapli.exemplo.tcpserver.protocol.TcpRequest;
import eapli.exemplo.tcpserver.protocol.TcpResponse;

import java.io.IOException;
import java.util.Scanner;

/**
 * Main menu for the Air Transport Company Collaborator remote client.
 *
 * <p>Each option builds a JSON {@link TcpRequest}, sends it to the server
 * via the active {@link TcpClientSession}, and presents the response in a
 * human-readable form.</p>
 *
 * <h3>Action→Handler mapping (server side)</h3>
 * <table border="1">
 *   <tr><th>Menu option</th><th>Action sent</th></tr>
 *   <tr><td>1. Add Aircraft</td><td>ADD_AIRCRAFT</td></tr>
 *   <tr><td>2. List Fleet</td><td>LIST_FLEET</td></tr>
 *   <tr><td>3. Retire Aircraft</td><td>RETIRE_AIRCRAFT</td></tr>
 *   <tr><td>4. Add Pilot</td><td>ADD_PILOT</td></tr>
 *   <tr><td>5. List Pilots</td><td>LIST_PILOTS</td></tr>
 *   <tr><td>6. Create Flight Route</td><td>CREATE_ROUTE</td></tr>
 *   <tr><td>7. Delete Flight Routes</td><td>DELETE_ROUTES</td></tr>
 *   <tr><td>0. Logout</td><td>LOGOUT</td></tr>
 * </table>
 */
public class AtccMainMenuUI {

    private static final String SEPARATOR  = "=============================================";
    private static final String SEPARATOR2 = "---------------------------------------------";

    private static final int OPT_ADD_AIRCRAFT  = 1;
    private static final int OPT_LIST_FLEET    = 2;
    private static final int OPT_RETIRE        = 3;
    private static final int OPT_ADD_PILOT     = 4;
    private static final int OPT_LIST_PILOTS   = 5;
    private static final int OPT_CREATE_ROUTE  = 6;
    private static final int OPT_DELETE_ROUTES = 7;
    private static final int OPT_REMOVE_PILOT  = 8;
    private static final int OPT_LOGOUT        = 0;

    private final TcpClientSession session;
    private final Scanner scanner;

    public AtccMainMenuUI(final TcpClientSession session) {
        this.session = session;
        this.scanner = new Scanner(System.in);
    }

    /** Runs the menu loop. Returns when the user logs out or the connection drops. */
    public void mainLoop() {
        boolean running = true;
        while (running && session.isAuthenticated()) {
            printMenu();
            final int choice = readInt();
            running = switch (choice) {
                case OPT_ADD_AIRCRAFT  -> { doAddAircraft();  yield true; }
                case OPT_LIST_FLEET    -> { doListFleet();    yield true; }
                case OPT_RETIRE        -> { doRetireAircraft(); yield true; }
                case OPT_ADD_PILOT     -> { doAddPilot();     yield true; }
                case OPT_LIST_PILOTS   -> { doListPilots();   yield true; }
                case OPT_CREATE_ROUTE  -> { doCreateRoute();  yield true; }
                case OPT_DELETE_ROUTES -> { doDeleteRoutes(); yield true; }
                case OPT_REMOVE_PILOT  -> { doRemovePilot();  yield true; }
                case OPT_LOGOUT        -> { doLogout();       yield false; }
                default -> {
                    System.out.println("[!] Invalid option. Please try again.");
                    yield true;
                }
            };
        }
    }

    // ── private: menu rendering ───────────────────────────────────────────────

    private void printMenu() {
        System.out.println("\n" + SEPARATOR);
        System.out.println("  Air Transport Company — Remote Menu");
        System.out.println(SEPARATOR);
        System.out.println("  " + OPT_ADD_AIRCRAFT  + ". Add Aircraft");
        System.out.println("  " + OPT_LIST_FLEET    + ". List Company Fleet");
        System.out.println("  " + OPT_RETIRE        + ". Retire Aircraft");
        System.out.println("  " + OPT_ADD_PILOT     + ". Add Pilot");
        System.out.println("  " + OPT_LIST_PILOTS   + ". List Pilot Roster");
        System.out.println("  " + OPT_CREATE_ROUTE  + ". Create Flight Route");
        System.out.println("  " + OPT_DELETE_ROUTES + ". Delete Flight Routes (by cutoff date)");
        System.out.println("  " + OPT_REMOVE_PILOT  + ". Remove Pilot");
        System.out.println(SEPARATOR);
        System.out.println("  " + OPT_LOGOUT        + ". Logout");
        System.out.println(SEPARATOR);
        System.out.print("Option: ");
    }

    // ── private: action implementations ──────────────────────────────────────

    private void doAddAircraft() {
        System.out.print("Registration number (e.g. CS-TPA): ");
        final String reg = scanner.nextLine().trim();
        System.out.print("Aircraft Model ID: ");
        final long modelId = readInt();
        System.out.print("Company IATA code: ");
        final String companyIata = scanner.nextLine().trim();
        System.out.print("Engine Model: ");
        final String engine = scanner.nextLine().trim();
        System.out.print("First Class Seats: ");
        final int firstClass = readInt();
        System.out.print("Business Class Seats: ");
        final int businessClass = readInt();
        System.out.print("Economy Class Seats: ");
        final int economyClass = readInt();
        System.out.print("Registration Country Code (e.g. PT): ");
        final String country = scanner.nextLine().trim();
        System.out.print("Operational Status (ACTIVE, IN_MAINTENANCE, RETIRED): ");
        final String status = scanner.nextLine().trim();

        if (reg.isBlank() || companyIata.isBlank() || engine.isBlank() || country.isBlank() || status.isBlank()) {
            System.out.println("[!] All fields are required.");
            return;
        }

        final String json = buildJson("ADD_AIRCRAFT", String.format(
                "{\"regNumber\":\"%s\",\"modelId\":%d,\"companyIata\":\"%s\",\"engine\":\"%s\",\"firstClass\":%d,\"businessClass\":%d,\"economyClass\":%d,\"countryCode\":\"%s\",\"status\":\"%s\"}",
                escape(reg), modelId, escape(companyIata), escape(engine), firstClass, businessClass, economyClass, escape(country), escape(status)
        ));
        final TcpResponse resp = sendRequest(json);
        if (resp == null) return;

        if ("OK".equals(resp.status())) {
            System.out.println("[OK] " + resp.message());
        } else {
            printError(resp);
        }
    }

    private void doListFleet() {
        System.out.print("Company IATA code: ");
        final String iata = scanner.nextLine().trim();
        if (iata.isBlank()) { System.out.println("[!] IATA code cannot be empty."); return; }

        System.out.print("Filter type (0 = None, 1 = Model ID, 2 = Manufacturer, 3 = Capacity): ");
        int type = readInt();
        if (type < 0) type = 0;

        String dataJson = "{\"iataCode\":\"" + escape(iata) + "\"";
        if (type > 0) {
            System.out.print("Filter value: ");
            String compare = scanner.nextLine().trim();
            if (type == 1 || type == 3) {
                dataJson += ",\"type\":" + type + ",\"compare\":" + compare;
            } else {
                dataJson += ",\"type\":" + type + ",\"compare\":\"" + escape(compare) + "\"";
            }
        }
        dataJson += "}";

        final String json = buildJson("LIST_FLEET", dataJson);
        final TcpResponse resp = sendRequest(json);
        if (resp == null) return;

        if ("OK".equals(resp.status())) {
            System.out.println("[OK] " + resp.message());
            printFleet(resp.data());
        } else {
            printError(resp);
        }
    }

    private void doRetireAircraft() {
        System.out.print("Aircraft registration number: ");
        final String reg = scanner.nextLine().trim();
        if (reg.isBlank()) { System.out.println("[!] Registration cannot be empty."); return; }

        final String json = buildJson("RETIRE_AIRCRAFT",
                "{\"registration\":\"" + escape(reg) + "\"}");
        final TcpResponse resp = sendRequest(json);
        if (resp == null) return;

        if ("OK".equals(resp.status())) {
            System.out.println("[OK] " + resp.message());
        } else {
            printError(resp);
        }
    }

    private void doCreateRoute() {
        System.out.print("Route designator (e.g. TP1234): ");
        final String designator = scanner.nextLine().trim();
        System.out.print("Origin airport IATA code: ");
        final String origin = scanner.nextLine().trim();
        System.out.print("Destination airport IATA code: ");
        final String dest = scanner.nextLine().trim();

        if (designator.isBlank() || origin.isBlank() || dest.isBlank()) {
            System.out.println("[!] All fields are required.");
            return;
        }

        final String json = buildJson("CREATE_ROUTE",
                String.format("{\"designator\":\"%s\",\"originIata\":\"%s\",\"destIata\":\"%s\"}",
                        escape(designator), escape(origin), escape(dest)));
        final TcpResponse resp = sendRequest(json);
        if (resp == null) return;

        if ("OK".equals(resp.status())) {
            System.out.println("[OK] " + resp.message());
            if (resp.data() != null) {
                System.out.println("     Designator : " + resp.data().path("designator").asText());
                System.out.println("     Origin     : " + resp.data().path("origin").asText());
                System.out.println("     Destination: " + resp.data().path("destination").asText());
            }
        } else {
            printError(resp);
        }
    }

    private void doDeleteRoutes() {
        System.out.print("Delete routes with no flights after (ISO-8601, e.g. 2025-12-31T23:59:59): ");
        final String dt = scanner.nextLine().trim();
        if (dt.isBlank()) { System.out.println("[!] Date-time cannot be empty."); return; }

        final String json = buildJson("DELETE_ROUTES",
                "{\"beforeDateTime\":\"" + escape(dt) + "\"}");
        final TcpResponse resp = sendRequest(json);
        if (resp == null) return;

        if ("OK".equals(resp.status())) {
            System.out.println("[OK] " + resp.message());
        } else {
            printError(resp);
        }
    }

    private void doAddPilot() {
        System.out.print("System Username: ");
        final String username = scanner.nextLine().trim();
        System.out.print("Password: ");
        final String password = scanner.nextLine().trim();
        System.out.print("First Name: ");
        final String firstName = scanner.nextLine().trim();
        System.out.print("Last Name: ");
        final String lastName = scanner.nextLine().trim();
        System.out.print("Email: ");
        final String email = scanner.nextLine().trim();
        System.out.print("Phone Number: ");
        final String phone = scanner.nextLine().trim();
        System.out.print("Company IATA code: ");
        final String companyIata = scanner.nextLine().trim();

        System.out.print("Certified Aircraft Model IDs (comma-separated): ");
        final String modelsStr = scanner.nextLine().trim();

        if (username.isBlank() || password.isBlank() || firstName.isBlank() || lastName.isBlank() || email.isBlank() || phone.isBlank() || companyIata.isBlank() || modelsStr.isBlank()) {
            System.out.println("[!] All fields are required.");
            return;
        }

        StringBuilder modelsJsonArray = new StringBuilder("[");
        String[] parts = modelsStr.split(",");
        for (int i = 0; i < parts.length; i++) {
            modelsJsonArray.append(parts[i].trim());
            if (i < parts.length - 1) modelsJsonArray.append(",");
        }
        modelsJsonArray.append("]");

        final String json = buildJson("ADD_PILOT", String.format(
                "{\"username\":\"%s\",\"password\":\"%s\",\"firstName\":\"%s\",\"lastName\":\"%s\",\"email\":\"%s\",\"phoneNumber\":\"%s\",\"companyIata\":\"%s\",\"certifiedModelIds\":%s}",
                escape(username), escape(password), escape(firstName), escape(lastName), escape(email), escape(phone), escape(companyIata), modelsJsonArray.toString()
        ));
        final TcpResponse resp = sendRequest(json);
        if (resp == null) return;

        if ("OK".equals(resp.status())) {
            System.out.println("[OK] " + resp.message());
        } else {
            printError(resp);
        }
    }

    private void doListPilots() {
        final String json = buildJson("LIST_PILOTS", null);
        final TcpResponse resp = sendRequest(json);
        if (resp == null) return;

        if ("OK".equals(resp.status())) {
            System.out.println("[OK] " + resp.message());
            printPilots(resp.data());
        } else {
            printError(resp);
        }
    }

    private void doRemovePilot() {
        System.out.print("Pilot Username to remove/deactivate: ");
        final String username = scanner.nextLine().trim();
        if (username.isBlank()) { System.out.println("[!] Username cannot be empty."); return; }

        final String json = buildJson("REMOVE_PILOT",
                "{\"username\":\"" + escape(username) + "\"}");
        final TcpResponse resp = sendRequest(json);
        if (resp == null) return;

        if ("OK".equals(resp.status())) {
            System.out.println("[OK] " + resp.message());
        } else {
            printError(resp);
        }
    }

    private void doLogout() {
        System.out.println("\nLogging out…");
        final TcpResponse resp = session.logout();
        System.out.println("[" + resp.status() + "] " + resp.message());
    }

    // ── private: I/O helpers ──────────────────────────────────────────────────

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

    private void printFleet(final JsonNode data) {
        if (data == null) return;
        System.out.println(SEPARATOR2);
        final JsonNode fleet = data.path("fleet");
        if (fleet.isArray()) {
            for (final JsonNode entry : fleet) {
                System.out.printf("  %-12s | %-10s | %s%n",
                        entry.path("registration").asText(),
                        entry.path("status").asText(),
                        entry.path("company").asText());
            }
        }
        System.out.println(SEPARATOR2);
    }

    private void printPilots(final JsonNode data) {
        if (data == null) return;
        System.out.println(SEPARATOR2);
        final JsonNode pilots = data.path("pilots");
        if (pilots.isArray()) {
            for (final JsonNode p : pilots) {
                System.out.printf("  %-20s | Company: %-6s | Certs: %d | %s%n",
                        p.path("username").asText(),
                        p.path("company").asText(),
                        p.path("certifiedModelsCount").asInt(),
                        p.path("active").asBoolean() ? "Active" : "Inactive");
            }
        }
        System.out.println(SEPARATOR2);
    }

    private void printError(final TcpResponse resp) {
        if ("UNAUTHORIZED".equals(resp.status())) {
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
