package eapli.exemplo.tcpserver.handlers;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import eapli.exemplo.tcpserver.protocol.TcpRequest;
import eapli.exemplo.tcpserver.protocol.TcpResponse;
import eapli.exemplo.tcpserver.session.SessionManager;
import eapli.exemplo.weathermanagement.application.ConsultWeatherDataController;
import eapli.exemplo.weathermanagement.dto.WeatherDataDTO;

import java.time.LocalDate;
import java.util.List;

public class ConsultWeatherDataHandler {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    public TcpResponse handle(final TcpRequest request) {
        final var maybeSession = SessionManager.getInstance().validate(request.token());
        if (maybeSession.isEmpty()) {
            return TcpResponse.unauthorized();
        }

        final var data = request.data();
        if (data == null || !data.has("areaCode") || !data.has("date")) {
            return TcpResponse.error("Missing required fields: 'areaCode' and 'date'.");
        }

        try {
            final String areaCode = data.get("areaCode").asText().trim();
            final LocalDate date  = LocalDate.parse(data.get("date").asText().trim());

            final ConsultWeatherDataController ctrl = new ConsultWeatherDataController();
            final List<WeatherDataDTO> results = ctrl.consultWeatherData(areaCode, date);

            final ArrayNode entries = MAPPER.createArrayNode();
            for (final WeatherDataDTO w : results) {
                final ObjectNode entry = MAPPER.createObjectNode();
                entry.put("areaCode", w.areaCode);
                entry.put("date",     w.referenceDate.toString());
                entry.put("source",   w.source);
                // condições como string
                final ArrayNode conds = MAPPER.createArrayNode();
                for (final String c : w.conditions) {
                    conds.add(c);
                }
                entry.set("conditions", conds);
            }

            final ObjectNode responseData = MAPPER.createObjectNode();
            responseData.set("entries", entries);

            return TcpResponse.ok(results.size() + " weather record(s) found.", responseData);

        } catch (final Exception e) {
            return TcpResponse.error("Error consulting weather data: " + e.getMessage());
        }
    }
}