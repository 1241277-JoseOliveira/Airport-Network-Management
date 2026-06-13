package eapli.exemplo.tcpserver.handlers;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import eapli.exemplo.tcpserver.protocol.TcpRequest;
import eapli.exemplo.tcpserver.protocol.TcpResponse;
import eapli.exemplo.tcpserver.session.SessionManager;
import eapli.exemplo.weathermanagement.application.ImportBulkWeatherDataController;
import eapli.exemplo.weathermanagement.application.BulkImportResult;

import java.io.*;
import java.util.Base64;

public class ImportBulkWeatherDataHandler {

    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static final String REQUIRED_ROLE = "WEATHER_PERSON";

    public TcpResponse handle(final TcpRequest request) {
        final var maybeSession = SessionManager.getInstance().validate(request.token());
        if (maybeSession.isEmpty() || !REQUIRED_ROLE.equals(maybeSession.get().role())) {
            return TcpResponse.unauthorized();
        }

        final var data = request.data();
        if (data == null || !data.has("format") || !data.has("data")) {
            return TcpResponse.error("Missing required fields: 'format' and 'data'.");
        }

        final String format  = data.get("format").asText().trim().toUpperCase();
        final String encoded = data.get("data").asText();

        if (!"CSV".equals(format)) {
            return TcpResponse.error("Unsupported format: " + format + ". Only CSV is supported.");
        }

        try {
            final byte[] fileBytes = Base64.getDecoder().decode(encoded);
            final File tempFile = File.createTempFile("weather_import_", ".csv");
            tempFile.deleteOnExit();
            try (FileOutputStream fos = new FileOutputStream(tempFile)) {
                fos.write(fileBytes);
            }
            final ImportBulkWeatherDataController ctrl = new ImportBulkWeatherDataController();
            final BulkImportResult result = ctrl.importFromFile(tempFile.getAbsolutePath());

            final ObjectNode responseData = MAPPER.createObjectNode();
            responseData.put("imported", result.success());
            responseData.put("skipped",  result.skipped());

            return TcpResponse.ok(
                    "Bulk import complete: " + result.success() + " imported, " + result.skipped() + " skipped.",
                    responseData);

        } catch (final Exception e) {
            return TcpResponse.error("Error importing bulk weather data: " + e.getMessage());
        }
    }
}