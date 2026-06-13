package eapli.exemplo.tcpserver.handlers;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import eapli.exemplo.pilotmanagement.application.DeactivatePilotController;
import eapli.exemplo.pilotmanagement.dto.PilotDTO;
import eapli.exemplo.tcpserver.protocol.TcpRequest;
import eapli.exemplo.tcpserver.protocol.TcpResponse;
import eapli.exemplo.tcpserver.session.SessionManager;

/**
 * Handles {@code REMOVE_PILOT} requests.
 *
 * <p>Required data fields: {@code username} — the system username of the pilot to deactivate.</p>
 *
 * <p>Required role: {@code AIR_TRANSPORT_COMPANY_COLLABORATOR}.</p>
 */
public class DeactivatePilotHandler {

    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static final String REQUIRED_ROLE = "AIR_TRANSPORT_COMPANY_COLLABORATOR";

    public TcpResponse handle(final TcpRequest request) {
        // 1. Validate token and role
        final var maybeSession = SessionManager.getInstance().validate(request.token());
        if (maybeSession.isEmpty() || !REQUIRED_ROLE.equals(maybeSession.get().role())) {
            return TcpResponse.unauthorized();
        }

        // 2. Extract data
        final var data = request.data();
        if (data == null || !data.has("username")) {
            return TcpResponse.error("Missing field: 'username'");
        }

        final String username = data.get("username").asText().trim();
        if (username.isBlank()) {
            return TcpResponse.error("Field 'username' must not be empty");
        }

        // 3. Execute use case
        try {
            final DeactivatePilotController ctrl = new DeactivatePilotController();
            final PilotDTO deactivated = ctrl.deactivatePilotForTcp(username);

            final ObjectNode responseData = MAPPER.createObjectNode();
            responseData.put("username", deactivated.systemUsername);
            responseData.put("active", deactivated.active);

            return TcpResponse.ok(
                    "Pilot '" + username + "' has been successfully removed/deactivated.",
                    responseData
            );
        } catch (final IllegalArgumentException | IllegalStateException e) {
            return TcpResponse.error(e.getMessage());
        } catch (final Exception e) {
            return TcpResponse.error("Internal error: " + e.getMessage());
        }
    }
}
