package eapli.exemplo.tcpserver.handlers;

import com.fasterxml.jackson.databind.ObjectMapper;
import eapli.exemplo.flightplanmanagement.application.InsertFlightWeatherDataController;
import eapli.exemplo.flightplanmanagement.domain.FlightPlan;
import eapli.exemplo.tcpserver.protocol.TcpRequest;
import eapli.exemplo.tcpserver.protocol.TcpResponse;
import eapli.exemplo.tcpserver.session.SessionManager;

import java.util.List;

/**
 * Handles INSERT_WEATHER requests over TCP (US082).
 *
 * <p>Expected JSON payload:
 * <pre>
 * {
 *   "action": "INSERT_WEATHER",
 *   "token": "<session-token>",
 *   "data": {
 *     "weatherData": "<flight-designator>"
 *   }
 * }
 * </pre>
 *
 * <p>The {@code weatherData} field is interpreted as the flight designator
 * (e.g. "TAP1234") of the plan to which weather data should be applied.
 *
 * <p>Authorization: only authenticated users with the PILOT role may call this.
 */
public class InsertWeatherDataHandler {

    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static final String REQUIRED_ROLE = "PILOT";

    public TcpResponse handle(final TcpRequest request) {
        // AC1 – session and role validation
        final var maybeSession = SessionManager.getInstance().validate(request.token());
        if (maybeSession.isEmpty() || !REQUIRED_ROLE.equals(maybeSession.get().role())) {
            return TcpResponse.unauthorized();
        }

        // AC3 – validate presence of the required field
        final var data = request.data();
        if (data == null || !data.has("weatherData")) {
            return TcpResponse.error("Missing weather data.");
        }

        final String flightDesignator = data.get("weatherData").asText();
        if (flightDesignator == null || flightDesignator.isBlank()) {
            return TcpResponse.error("Missing weather data.");
        }

        System.out.println("[InsertWeatherDataHandler] Received INSERT_WEATHER request for plan: "
                + flightDesignator);

        try {
            final InsertFlightWeatherDataController controller = new InsertFlightWeatherDataController();

            // Locate the flight plan by designator among the eligible plans
            final List<FlightPlan> eligiblePlans = controller.listFlightPlans();
            FlightPlan target = null;
            for (final FlightPlan p : eligiblePlans) {
                if (p.flightDesignator().value().equalsIgnoreCase(flightDesignator)) {
                    target = p;
                    break;
                }
            }

            if (target == null) {
                return TcpResponse.error(
                        "Flight plan not found or not eligible for weather insertion: " + flightDesignator);
            }

            // AC4 – apply weather data (domain method handles status reset)
            final String result = controller.applyWeatherToFlightPlan(target);

            System.out.println("[InsertWeatherDataHandler] Result: " + result);
            return TcpResponse.ok(result, null);

        } catch (final Exception e) {
            System.err.println("[InsertWeatherDataHandler] Error: " + e.getMessage());
            return TcpResponse.error("Failed to insert weather data: " + e.getMessage());
        }
    }
}
