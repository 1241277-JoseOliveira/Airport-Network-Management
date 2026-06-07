package eapli.exemplo.tcpserver.handlers;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import eapli.exemplo.pilotmanagement.application.AddPilotController;
import eapli.exemplo.pilotmanagement.domain.Pilot;
import eapli.exemplo.tcpserver.protocol.TcpRequest;
import eapli.exemplo.tcpserver.protocol.TcpResponse;
import eapli.exemplo.tcpserver.session.SessionManager;

import java.util.HashSet;
import java.util.Set;

/**
 * Handles {@code ADD_PILOT} requests.
 *
 * <p>Required data fields:
 * <ul>
 *   <li>{@code username} — System username of the pilot</li>
 *   <li>{@code password} — Login password for the pilot</li>
 *   <li>{@code firstName} — Pilot's first name</li>
 *   <li>{@code lastName} — Pilot's last name</li>
 *   <li>{@code email} — Pilot's email</li>
 *   <li>{@code phoneNumber} — Pilot's phone number</li>
 *   <li>{@code companyIata} — IATA code of the company to assign the pilot to</li>
 *   <li>{@code certifiedModelIds} — Array of Long IDs of the aircraft models the pilot is certified for</li>
 * </ul>
 * </p>
 *
 * <p>Required role: {@code AIR_TRANSPORT_COMPANY_COLLABORATOR}.</p>
 */
public class AddPilotHandler {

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
        if (data == null
                || !data.has("username") || !data.has("password")
                || !data.has("firstName") || !data.has("lastName")
                || !data.has("email") || !data.has("phoneNumber")
                || !data.has("companyIata") || !data.has("certifiedModelIds")) {
            return TcpResponse.error("Missing required fields.");
        }

        final String username = data.get("username").asText().trim();
        final String password = data.get("password").asText();
        final String firstName = data.get("firstName").asText().trim();
        final String lastName = data.get("lastName").asText().trim();
        final String email = data.get("email").asText().trim();
        final String phoneNumber = data.get("phoneNumber").asText().trim();
        final String companyIata = data.get("companyIata").asText().trim();

        final Set<Long> certifiedModelIds = new HashSet<>();
        final JsonNode modelsNode = data.get("certifiedModelIds");
        if (modelsNode.isArray()) {
            for (final JsonNode idNode : modelsNode) {
                certifiedModelIds.add(idNode.asLong());
            }
        }

        // 3. Execute use case
        try {
            final AddPilotController ctrl = new AddPilotController();
            final Pilot pilot = ctrl.addPilotForUser(username, password, firstName, lastName,
                    email, phoneNumber, companyIata, certifiedModelIds);

            final ObjectNode responseData = MAPPER.createObjectNode();
            responseData.put("username", pilot.identity().toString());
            responseData.put("companyIata", companyIata);

            return TcpResponse.ok("Pilot '" + username + "' created successfully.", responseData);

        } catch (IllegalArgumentException | IllegalStateException e) {
            return TcpResponse.error(e.getMessage());
        } catch (Exception e) {
            return TcpResponse.error("Internal error: " + e.getMessage());
        }
    }
}
