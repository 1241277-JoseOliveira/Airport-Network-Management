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
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Handles CONSULT_WEATHER requests (US043).
 */
public class ConsultWeatherHandler {

    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public TcpResponse handle(final TcpRequest request) {
        final var maybeSession = SessionManager.getInstance().validate(request.token());
        if (maybeSession.isEmpty()) {
            return TcpResponse.unauthorized();
        }

        final var data = request.data();
        if (data == null || !data.has("areaCode") || !data.has("referenceDate")) {
            return TcpResponse.error("Missing areaCode or referenceDate.");
        }

        final String areaCode = data.get("areaCode").asText();
        final String referenceDateStr = data.get("referenceDate").asText();

        try {
            LocalDate referenceDate = LocalDate.parse(referenceDateStr, DATE_FORMATTER);
            ConsultWeatherDataController controller = new ConsultWeatherDataController();
            
            List<WeatherDataDTO> results = controller.consultWeatherData(areaCode, referenceDate);
            
            ObjectNode responseData = MAPPER.createObjectNode();
            ArrayNode weatherArray = responseData.putArray("weather");
            
            for (WeatherDataDTO dto : results) {
                ObjectNode dtoNode = MAPPER.createObjectNode();
                dtoNode.put("source", dto.source);
                dtoNode.put("referenceDate", dto.referenceDate.toString());
                ArrayNode conditionsArray = dtoNode.putArray("conditions");
                for (String cond : dto.conditions) {
                    conditionsArray.add(cond);
                }
                weatherArray.add(dtoNode);
            }
            
            return TcpResponse.ok("Weather data retrieved.", responseData);

        } catch (Exception e) {
            return TcpResponse.error("Failed to consult weather data: " + e.getMessage());
        }
    }
}
