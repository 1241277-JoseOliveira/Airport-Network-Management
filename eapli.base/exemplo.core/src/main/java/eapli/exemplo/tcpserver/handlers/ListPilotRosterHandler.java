package eapli.exemplo.tcpserver.handlers;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import eapli.exemplo.pilotmanagement.application.ListPilotRosterController;
import eapli.exemplo.pilotmanagement.dto.PilotDTO;
import eapli.exemplo.tcpserver.protocol.TcpRequest;
import eapli.exemplo.tcpserver.protocol.TcpResponse;
import eapli.exemplo.tcpserver.session.SessionManager;
import eapli.exemplo.tcpserver.session.SessionManager.Session;

/**
 * Handles {@code LIST_PILOTS} requests.
 *
 * <p>Lists the pilot roster of the company associated with the authenticated
 * TCP collaborator.</p>
 *
 * <h3>Design note</h3>
 * <p>The standard {@link ListPilotRosterController#listPilotRoster()} resolves
 * the user's company via {@code AuthzRegistry.session()}, which requires an
 * active EAPLI session. In the TCP server context the active session is
 * maintained by the {@link SessionManager} — not the EAPLI registry —
 * so that method would throw.</p>
 *
 * <p>Instead this handler uses
 * {@link ListPilotRosterController#listPilotRosterForUser(String)}, which
 * accepts the username explicitly and delegates directly to the repositories,
 * bypassing the {@code AuthzRegistry} dependency. Role enforcement is performed
 * here, before the controller is invoked.</p>
 *
 * <p>Required role: {@code AIR_TRANSPORT_COMPANY_COLLABORATOR}.</p>
 */
public class ListPilotRosterHandler {

    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static final String REQUIRED_ROLE = "AIR_TRANSPORT_COMPANY_COLLABORATOR";

    public TcpResponse handle(final TcpRequest request) {
        // 1. Validate token and role
        final var maybeSession = SessionManager.getInstance().validate(request.token());
        if (maybeSession.isEmpty() || !REQUIRED_ROLE.equals(maybeSession.get().role())) {
            return TcpResponse.unauthorized();
        }

        final Session tcpSession = maybeSession.get();
        final String username = tcpSession.username();

        // 2. Execute use case — pass the username directly to bypass AuthzRegistry.session()
        try {
            final ListPilotRosterController ctrl = new ListPilotRosterController();
            final Iterable<PilotDTO> pilots = ctrl.listPilotRosterForUser(username);

            final ArrayNode pilotArray = MAPPER.createArrayNode();
            int count = 0;
            for (final PilotDTO dto : pilots) {
                final ObjectNode node = MAPPER.createObjectNode();
                node.put("username",             dto.systemUsername);
                node.put("company",              dto.companyIataCode);
                node.put("certifiedModelsCount", dto.certifiedModelsCount);
                node.put("active",               dto.active);
                pilotArray.add(node);
                count++;
            }

            final ObjectNode responseData = MAPPER.createObjectNode();
            responseData.put("count", count);
            responseData.set("pilots", pilotArray);

            return TcpResponse.ok(count + " pilot(s) found.", responseData);

        } catch (final IllegalArgumentException | IllegalStateException e) {
            return TcpResponse.error(e.getMessage());
        } catch (final Exception e) {
            return TcpResponse.error("Internal error: " + e.getMessage());
        }
    }
}
