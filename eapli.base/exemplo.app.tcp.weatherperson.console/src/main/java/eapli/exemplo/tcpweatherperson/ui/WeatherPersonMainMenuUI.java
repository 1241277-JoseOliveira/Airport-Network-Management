package eapli.exemplo.tcpweatherperson.ui;

import com.fasterxml.jackson.databind.JsonNode;
import eapli.exemplo.tcpweatherperson.session.TcpClientSession;
import eapli.exemplo.tcpserver.protocol.TcpRequest;
import eapli.exemplo.tcpserver.protocol.TcpResponse;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;
import java.util.Scanner;

/**
 * Main menu for the Weather Person remote client (US44).
 *
 * <p>Each option builds a JSON {@link TcpRequest}, sends it to the server
 * via the active {@link TcpClientSession}, and presents the response.
 * No direct database interaction is performed by this client.</p>
 *
 * <h3>Action → Handler mapping (server side)</h3>
 * <table border="1">
 *   <tr><th>Menu option</th><th>Action sent</th><th>User Story</th></tr>
 *   <tr><td>1. Register Weather Data</td><td>REGISTER_WEATHER</td><td>US041</td></tr>
 *   <tr><td>2. Import Bulk Weather Data</td><td>IMPORT_BULK_WEATHER</td><td>US042</td></tr>
 *   <tr><td>3. Consult Weather Data</td><td>CONSULT_WEATHER</td><td>US043</td></tr>
 *   <tr><td>0. Logout</td><td>LOGOUT</td><td>—</td></tr>
 * </table>
 */
public class WeatherPersonMainMenuUI {

    private static final String SEPARATOR  = "=============================================";
    private static final String SEPARATOR2 = "---------------------------------------------";

    private static final int OPT_REGISTER_WEATHER = 1;  // US041
    private static final int OPT_IMPORT_BULK      = 2;  // US042
    private static final int OPT_CONSULT_WEATHER  = 3;  // US043
    private static final int OPT_LOGOUT           = 0;

    private final TcpClientSession session;
    private final Scanner scanner;

    public WeatherPersonMainMenuUI(final TcpClientSession session) {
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
                case OPT_REGISTER_WEATHER -> { doRegisterWeather(); yield true; }
                case OPT_IMPORT_BULK      -> { doImportBulk();      yield true; }
                case OPT_CONSULT_WEATHER  -> { doConsultWeather();  yield true; }
                case OPT_LOGOUT           -> { doLogout();          yield false; }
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
        System.out.println("  Weather Person — Remote Menu");
        System.out.println(SEPARATOR);
        System.out.println("  " + OPT_REGISTER_WEATHER + ". Register Weather Data");
        System.out.println("  " + OPT_IMPORT_BULK      + ". Import Bulk Weather Data (CSV)");
        System.out.println("  " + OPT_CONSULT_WEATHER  + ". Consult Weather Data");
        System.out.println(SEPARATOR);
        System.out.println("  " + OPT_LOGOUT           + ". Logout");
        System.out.println(SEPARATOR);
        System.out.print("Option: ");
    }

    // ── US041: Register weather data ──────────────────────────────────────────

    private void doRegisterWeather() {
        System.out.print("Air Control Area code: ");
        final String areaCode = scanner.nextLine().trim();

        System.out.print("Date (yyyy-MM-dd): ");
        final String date = scanner.nextLine().trim();

        System.out.print("Temperature (°C): ");
        final String temperature = scanner.nextLine().trim();

        System.out.print("Wind speed (m/s): ");
        final String windSpeed = scanner.nextLine().trim();

        System.out.print("Wind direction (degrees from North, 0-360): ");
        final String windDirection = scanner.nextLine().trim();

        System.out.print("Humidity (%, optional — press Enter to skip): ");
        final String humidity = scanner.nextLine().trim();

        System.out.print("Precipitation (mm, optional — press Enter to skip): ");
        final String precipitation = scanner.nextLine().trim();

        if (areaCode.isBlank() || date.isBlank() || temperature.isBlank()
                || windSpeed.isBlank() || windDirection.isBlank()) {
            System.out.println("[!] Area code, date, temperature, wind speed and direction are required.");
            return;
        }

        final String dataJson = String.format(
                "{\"areaCode\":\"%s\",\"date\":\"%s\",\"temperature\":%s,"
                + "\"windSpeed\":%s,\"windDirection\":%s,"
                + "\"humidity\":%s,\"precipitation\":%s}",
                escape(areaCode), escape(date),
                temperature, windSpeed, windDirection,
                humidity.isBlank()      ? "null" : humidity,
                precipitation.isBlank() ? "null" : precipitation);

        sendAndPrint("REGISTER_WEATHER", dataJson);
    }

    // ── US042: Import bulk weather data ───────────────────────────────────────

    private void doImportBulk() {
        System.out.print("CSV file path: ");
        final String filePath = scanner.nextLine().trim();

        if (filePath.isBlank()) {
            System.out.println("[!] File path cannot be empty.");
            return;
        }

        final Path path = Path.of(filePath);
        if (!Files.exists(path)) {
            System.out.println("[ERROR] File not found: " + filePath);
            return;
        }

        if (!filePath.toLowerCase().endsWith(".csv")) {
            System.out.println("[ERROR] Only CSV files are accepted.");
            return;
        }

        final byte[] fileBytes;
        try {
            fileBytes = Files.readAllBytes(path);
        } catch (final IOException e) {
            System.out.println("[ERROR] Could not read file: " + e.getMessage());
            return;
        }

        final String encoded = Base64.getEncoder().encodeToString(fileBytes);
        System.out.println("[INFO] Sending " + fileBytes.length + " bytes...");

        final String dataJson = String.format(
                "{\"format\":\"CSV\",\"data\":\"%s\"}", encoded);

        final TcpResponse resp = doSend("IMPORT_BULK_WEATHER", dataJson);
        if (resp == null) return;

        if ("OK".equals(resp.status())) {
            System.out.println("[OK] " + resp.message());
            if (resp.data() != null) {
                System.out.println("     Records imported : " + resp.data().path("imported").asInt());
                System.out.println("     Records skipped  : " + resp.data().path("skipped").asInt());
            }
        } else {
            printError(resp);
        }
    }

    // ── US043: Consult weather data ───────────────────────────────────────────

    private void doConsultWeather() {
        System.out.print("Air Control Area code: ");
        final String areaCode = scanner.nextLine().trim();

        System.out.print("Date (yyyy-MM-dd): ");
        final String date = scanner.nextLine().trim();

        if (areaCode.isBlank() || date.isBlank()) {
            System.out.println("[!] Area code and date are required.");
            return;
        }

        final String dataJson = String.format(
                "{\"areaCode\":\"%s\",\"date\":\"%s\"}", escape(areaCode), escape(date));

        final TcpResponse resp = doSend("CONSULT_WEATHER", dataJson);
        if (resp == null) return;

        if ("OK".equals(resp.status())) {
            System.out.println("[OK] " + resp.message());
            printWeatherData(resp.data());
        } else {
            printError(resp);
        }
    }

    // ── Logout ────────────────────────────────────────────────────────────────

    private void doLogout() {
        System.out.println("\nLogging out…");
        final TcpResponse resp = session.logout();
        System.out.println("[" + resp.status() + "] " + resp.message());
    }

    // ── private: I/O helpers ──────────────────────────────────────────────────

    private void sendAndPrint(final String action, final String dataJson) {
        final TcpResponse resp = doSend(action, dataJson);
        if (resp == null) return;
        if ("OK".equals(resp.status())) {
            System.out.println("[OK] " + resp.message());
        } else {
            printError(resp);
        }
    }

    private TcpResponse doSend(final String action, final String dataJson) {
        try {
            final String token = session.token();
            final String data  = (dataJson == null) ? "null" : dataJson;
            final String json  = String.format(
                    "{\"action\":\"%s\",\"token\":\"%s\",\"data\":%s}",
                    action, token, data);
            final TcpRequest request = TcpRequest.fromJson(json);
            return session.connection().send(request);
        } catch (final IOException e) {
            System.out.println("[ERROR] Network error: " + e.getMessage());
            return null;
        }
    }

    private void printWeatherData(final JsonNode data) {
        if (data == null) return;
        System.out.println(SEPARATOR2);

        final JsonNode entries = data.path("entries");
        if (entries.isArray() && !entries.isEmpty()) {
            for (final JsonNode entry : entries) {
                printSingleEntry(entry);
                System.out.println(SEPARATOR2);
            }
        } else {
            printSingleEntry(data);
            System.out.println(SEPARATOR2);
        }
    }

    private void printSingleEntry(final JsonNode entry) {
        System.out.printf("  Area        : %s%n", entry.path("areaCode").asText("-"));
        System.out.printf("  Date        : %s%n", entry.path("date").asText("-"));
        System.out.printf("  Temperature : %s °C%n", entry.path("temperature").asText("-"));
        System.out.printf("  Wind speed  : %s m/s%n", entry.path("windSpeed").asText("-"));
        System.out.printf("  Wind dir.   : %s °%n", entry.path("windDirection").asText("-"));
        System.out.printf("  Humidity    : %s %%%n", entry.path("humidity").asText("-"));
        System.out.printf("  Precip.     : %s mm%n", entry.path("precipitation").asText("-"));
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
