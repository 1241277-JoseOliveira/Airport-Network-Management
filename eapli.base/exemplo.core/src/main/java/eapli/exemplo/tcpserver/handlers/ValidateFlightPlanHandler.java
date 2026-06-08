package eapli.exemplo.tcpserver.handlers;

import com.fasterxml.jackson.databind.ObjectMapper;
import eapli.exemplo.tcpserver.protocol.TcpRequest;
import eapli.exemplo.tcpserver.protocol.TcpResponse;
import eapli.exemplo.tcpserver.session.SessionManager;
import eapli.exemplo.flightplanmanagement.application.ValidateFlightPlanController;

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

        ValidateFlightPlanController controller = new ValidateFlightPlanController();
        
        eapli.exemplo.flightplanmanagement.domain.FlightPlan plan = null;
        for (eapli.exemplo.flightplanmanagement.domain.FlightPlan p : controller.listDraftFlightPlans()) {
            if (p.flightDesignator().value().equalsIgnoreCase(flightPlanId)) {
                plan = p;
                break;
            }
        }

        if (plan == null) {
            return TcpResponse.error("Flight plan not found or not in DRAFT status: " + flightPlanId);
        }

        try {
            eapli.exemplo.flightplanmanagement.domain.SimulationResult result = controller.validateFlightPlan(plan);
            if (result.passed()) {
                return TcpResponse.ok(result.rawReport(), null);
            } else {
                return TcpResponse.error(result.toString());
            }
        } catch (Exception e) {
            return TcpResponse.error("Simulation error: " + e.getMessage());
        }
    }
}
