package eapli.exemplo.tcpserver.handlers;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import eapli.exemplo.flightplanmanagement.application.DeleteFlightRouteController;
import eapli.exemplo.tcpserver.protocol.TcpRequest;
import eapli.exemplo.tcpserver.protocol.TcpResponse;
import eapli.exemplo.tcpserver.session.SessionManager;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;

/**
 * Handles {@code DELETE_ROUTES} requests.
 *
 * <p>Deletes all flight routes that have no future flights scheduled after
 * the provided cutoff date-time.</p>
 *
 * <p>Required data fields:
 * <ul>
 *   <li>{@code beforeDateTime} — ISO-8601 date-time string (e.g.
 *       {@code 2025-12-31T23:59:59}). Routes with no flights after this
 *       instant are deleted.</li>
 * </ul>
 * </p>
 *
 * <p>Required role: {@code AIR_TRANSPORT_COMPANY_COLLABORATOR}.</p>
 */
public class DeleteFlightRouteHandler {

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
        if (data == null || !data.has("beforeDateTime")) {
            return TcpResponse.error("Missing field: 'beforeDateTime' (ISO-8601, e.g. 2025-12-31T23:59:59)");
        }

        final String dateTimeStr = data.get("beforeDateTime").asText().trim();
        if (dateTimeStr.isBlank()) {
            return TcpResponse.error("Field 'beforeDateTime' must not be empty");
        }

        // 3. Parse date-time
        final LocalDateTime cutoff;
        try {
            cutoff = LocalDateTime.parse(dateTimeStr);
        } catch (final DateTimeParseException e) {
            return TcpResponse.error("Invalid date-time format. Use ISO-8601, e.g. 2025-12-31T23:59:59");
        }

        // 4. Execute use case
        try {
            final DeleteFlightRouteController ctrl = new DeleteFlightRouteController();
            final int deleted = ctrl.deleteFlightRoute(cutoff);

            final ObjectNode responseData = MAPPER.createObjectNode();
            responseData.put("deletedCount", deleted);
            responseData.put("cutoffDateTime", dateTimeStr);

            return TcpResponse.ok(
                    deleted + " flight route(s) deleted (no future flights after " + dateTimeStr + ").",
                    responseData
            );
        } catch (final IllegalArgumentException e) {
            return TcpResponse.error(e.getMessage());
        } catch (final Exception e) {
            return TcpResponse.error("Internal error: " + e.getMessage());
        }
    }
}
