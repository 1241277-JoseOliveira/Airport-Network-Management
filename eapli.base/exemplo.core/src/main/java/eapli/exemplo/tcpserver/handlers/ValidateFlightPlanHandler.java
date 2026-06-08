package eapli.exemplo.tcpserver.handlers;

import com.fasterxml.jackson.databind.ObjectMapper;
import eapli.exemplo.tcpserver.protocol.TcpRequest;
import eapli.exemplo.tcpserver.protocol.TcpResponse;
import eapli.exemplo.tcpserver.session.SessionManager;

/**
 * Handles VALIDATE_FLIGHT_PLAN requests (US085).
 */
public class ValidateFlightPlanHandler {

    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static final String REQUIRED_ROLE = "PILOT";

    public TcpResponse handle(final TcpRequest request) {
        final var maybeSession = SessionManager.getInstance().validate(request.token());
        if (maybeSession.isEmpty() || !REQUIRED_ROLE.equals(maybeSession.get().role())) {
            return TcpResponse.unauthorized();
        }

        final var data = request.data();
        if (data == null || !data.has("flightPlanId")) {
            return TcpResponse.error("Missing flight plan ID.");
        }

        final String flightPlanId = data.get("flightPlanId").asText();

        System.out.println("[ValidateFlightPlanHandler] Received request to validate flight plan: " + flightPlanId);
        System.out.println("[ValidateFlightPlanHandler] Controller integration pending (US085).");
        // Note for US085: The handler only needs to call the appropriate existing Java Controller.
        // It should not rewrite the C simulation logic in Java.
        
        return TcpResponse.ok("Flight plan validation triggered successfully (stub).", null);
    }
}
