package eapli.exemplo.tcpserver.handlers;

import com.fasterxml.jackson.databind.ObjectMapper;
import eapli.exemplo.flightplanmanagement.application.ImportFlightPlanController;
import eapli.exemplo.flightplanmanagement.domain.FlightPlan;
import eapli.exemplo.tcpserver.protocol.TcpRequest;
import eapli.exemplo.tcpserver.protocol.TcpResponse;
import eapli.exemplo.tcpserver.session.SessionManager;

/**
 * Handles CREATE_FLIGHT_PLAN_FILE requests (US081).
 */
public class CreateFlightPlanFromFileHandler {

    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static final String REQUIRED_ROLE = "PILOT";

    public TcpResponse handle(final TcpRequest request) {
        final var maybeSession = SessionManager.getInstance().validate(request.token());
        if (maybeSession.isEmpty() || !REQUIRED_ROLE.equals(maybeSession.get().role())) {
            return TcpResponse.unauthorized();
        }

        final var data = request.data();
        if (data == null || !data.has("filePath")) {
            return TcpResponse.error("Missing file path.");
        }

        final String filePath = data.get("filePath").asText();
        final String aircraftRegStr = data.has("aircraftRegistration") ? data.get("aircraftRegistration").asText() : null;
        final String pilotUsernameStr = maybeSession.get().username();

        try {
            final ImportFlightPlanController ctrl = new ImportFlightPlanController();
            System.out.println("[CreateFlightPlanFromFileHandler] Trying to import from: " + filePath);
            FlightPlan flightPlan = ctrl.importFlightPlanForTcp(filePath, aircraftRegStr, pilotUsernameStr);
            
            return TcpResponse.ok("Flight plan imported successfully. ID: " + flightPlan.identity(), null);
        } catch (Exception e) {
            StringBuilder errorMsg = new StringBuilder(e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName());
            Throwable cause = e.getCause();
            while (cause != null) {
                errorMsg.append(" | Cause: ").append(cause.getMessage() != null ? cause.getMessage() : cause.getClass().getSimpleName());
                cause = cause.getCause();
            }
            return TcpResponse.error("Error importing flight plan: " + errorMsg.toString());
        }
    }
}
