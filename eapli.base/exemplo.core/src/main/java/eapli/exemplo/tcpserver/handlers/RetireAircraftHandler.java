package eapli.exemplo.tcpserver.handlers;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import eapli.exemplo.aircraftmanagement.application.RetireAircraftController;
import eapli.exemplo.aircraftmanagement.domain.Aircraft;
import eapli.exemplo.aircraftmanagement.domain.AircraftRegistration;
import eapli.exemplo.tcpserver.protocol.TcpRequest;
import eapli.exemplo.tcpserver.protocol.TcpResponse;
import eapli.exemplo.tcpserver.session.SessionManager;

/**
 * Handles {@code RETIRE_AIRCRAFT} requests.
 *
 * <p>Required data fields: {@code registration} — the aircraft registration number.</p>
 *
 * <p>Required role: {@code AIR_TRANSPORT_COMPANY_COLLABORATOR}.</p>
 */
public class RetireAircraftHandler {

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
        if (data == null || !data.has("registration")) {
            return TcpResponse.error("Missing field: 'registration'");
        }

        final String reg = data.get("registration").asText().trim();
        if (reg.isBlank()) {
            return TcpResponse.error("Field 'registration' must not be empty");
        }

        // 3. Execute use case
        try {
            final RetireAircraftController ctrl = new RetireAircraftController();
            final AircraftRegistration registration = new AircraftRegistration(reg);
            final Aircraft retired = ctrl.retireAircraft(registration);

            final ObjectNode responseData = MAPPER.createObjectNode();
            responseData.put("registration", retired.registration().toString());
            responseData.put("status", retired.status().toString());

            return TcpResponse.ok(
                    "Aircraft '" + reg + "' has been retired successfully.",
                    responseData
            );
        } catch (final IllegalArgumentException | IllegalStateException e) {
            return TcpResponse.error(e.getMessage());
        } catch (final Exception e) {
            return TcpResponse.error("Internal error: " + e.getMessage());
        }
    }
}
