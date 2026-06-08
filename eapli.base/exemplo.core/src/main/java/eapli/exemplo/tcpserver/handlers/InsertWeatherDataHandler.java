package eapli.exemplo.tcpserver.handlers;

import com.fasterxml.jackson.databind.ObjectMapper;
import eapli.exemplo.tcpserver.protocol.TcpRequest;
import eapli.exemplo.tcpserver.protocol.TcpResponse;
import eapli.exemplo.tcpserver.session.SessionManager;

/**
 * Handles INSERT_WEATHER requests (US082).
 */
public class InsertWeatherDataHandler {

    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static final String REQUIRED_ROLE = "PILOT";

    public TcpResponse handle(final TcpRequest request) {
        final var maybeSession = SessionManager.getInstance().validate(request.token());
        if (maybeSession.isEmpty() || !REQUIRED_ROLE.equals(maybeSession.get().role())) {
            return TcpResponse.unauthorized();
        }

        final var data = request.data();
        if (data == null || !data.has("weatherData")) {
            return TcpResponse.error("Missing weather data.");
        }

        final String weatherData = data.get("weatherData").asText();

        System.out.println("[InsertWeatherDataHandler] Received request to insert weather data: " + weatherData);
        System.out.println("[InsertWeatherDataHandler] Controller integration pending (US082).");

        return TcpResponse.ok("Weather data inserted successfully (stub).", null);
    }
}
