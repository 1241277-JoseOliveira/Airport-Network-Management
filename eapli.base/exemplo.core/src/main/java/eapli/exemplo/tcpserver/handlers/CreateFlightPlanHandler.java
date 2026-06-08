package eapli.exemplo.tcpserver.handlers;

import com.fasterxml.jackson.databind.ObjectMapper;
import eapli.exemplo.tcpserver.protocol.TcpRequest;
import eapli.exemplo.tcpserver.protocol.TcpResponse;
import eapli.exemplo.tcpserver.session.SessionManager;

/**
 * Handles CREATE_FLIGHT_PLAN requests (US080).
 */
public class CreateFlightPlanHandler {

    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static final String REQUIRED_ROLE = "PILOT";

    public TcpResponse handle(final TcpRequest request) {
        final var maybeSession = SessionManager.getInstance().validate(request.token());
        if (maybeSession.isEmpty() || !REQUIRED_ROLE.equals(maybeSession.get().role())) {
            return TcpResponse.unauthorized();
        }

        final var data = request.data();
        if (data == null || !data.has("details")) {
            return TcpResponse.error("Missing flight plan details.");
        }

        final String details = data.get("details").asText();

        // Placeholder for controller invocation
        System.out.println("[CreateFlightPlanHandler] Received request to create flight plan with details: " + details);
        System.out.println("[CreateFlightPlanHandler] Controller integration pending (US080).");

        return TcpResponse.ok("Flight plan creation simulated successfully (stub).", null);
    }
}
