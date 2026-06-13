package eapli.exemplo.tcpserver.handlers;

import com.fasterxml.jackson.databind.ObjectMapper;
import eapli.exemplo.tcpserver.protocol.TcpRequest;
import eapli.exemplo.tcpserver.protocol.TcpResponse;
import eapli.exemplo.tcpserver.session.SessionManager;
import eapli.exemplo.weathermanagement.application.RegisterWeatherDataController;
import eapli.exemplo.weathermanagement.domain.PrecipitationType;

import java.time.LocalDate;

public class RegisterWeatherDataHandler {

    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static final String REQUIRED_ROLE = "WEATHER_PERSON";

    public TcpResponse handle(final TcpRequest request) {
        final var maybeSession = SessionManager.getInstance().validate(request.token());
        if (maybeSession.isEmpty() || !REQUIRED_ROLE.equals(maybeSession.get().role())) {
            return TcpResponse.unauthorized();
        }

        final var data = request.data();
        if (data == null || !data.has("areaCode") || !data.has("date") || !data.has("temperature")
                || !data.has("windSpeed") || !data.has("windDirection")) {
            return TcpResponse.error("Missing required fields.");
        }

        try {
            final String areaCode      = data.get("areaCode").asText().trim();
            final LocalDate date       = LocalDate.parse(data.get("date").asText().trim());
            final double temperature   = data.get("temperature").asDouble();
            final double windSpeed     = data.get("windSpeed").asDouble();
            final double windDirection = data.get("windDirection").asDouble();
            final double humidity      = data.has("humidity") && !data.get("humidity").isNull()
                    ? data.get("humidity").asDouble() : 0.0;
            final double precipitation = data.has("precipitation") && !data.get("precipitation").isNull()
                    ? data.get("precipitation").asDouble() : 0.0;

            final RegisterWeatherDataController ctrl = new RegisterWeatherDataController();
            ctrl.registerWeatherData(areaCode, date, "TCP_STATION",
                    temperature, windDirection, windSpeed,
                    PrecipitationType.NONE, precipitation, humidity);

            return TcpResponse.ok("Weather data registered successfully for area " + areaCode + ".", null);

        } catch (final Exception e) {
            return TcpResponse.error("Error registering weather data: " + e.getMessage());
        }
    }
}