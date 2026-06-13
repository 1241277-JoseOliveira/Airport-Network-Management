package eapli.exemplo.tcpserver.handlers;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import eapli.exemplo.aircraftmanagement.domain.Aircraft;
import eapli.exemplo.companymanagement.application.ListCompanyFleetController;
import eapli.exemplo.companymanagement.domain.IataCode;
import eapli.exemplo.tcpserver.protocol.TcpRequest;
import eapli.exemplo.tcpserver.protocol.TcpResponse;
import eapli.exemplo.tcpserver.session.SessionManager;

import java.util.Map;

/**
 * Handles {@code LIST_FLEET} requests.
 *
 * <p>Required data fields: {@code iataCode} — the IATA code of the company
 * whose fleet to list.</p>
 *
 * <p>Required role: {@code AIR_TRANSPORT_COMPANY_COLLABORATOR}.</p>
 */
public class ListFleetHandler {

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
        if (data == null || !data.has("iataCode")) {
            return TcpResponse.error("Missing field: 'iataCode'");
        }

        final String iataStr = data.get("iataCode").asText();
        if (iataStr.isBlank()) {
            return TcpResponse.error("Field 'iataCode' must not be empty");
        }

        // 3. Execute use case
        try {
            final ListCompanyFleetController ctrl = new ListCompanyFleetController();
            final IataCode iataCode = new IataCode(iataStr);
            
            Map.Entry<String, java.util.List<Aircraft>> result;
            
            if (data.has("type") && data.has("compare")) {
                int type = data.get("type").asInt();
                Object compareObj = null;
                
                if (type == 1) {
                    Long modelId = data.get("compare").asLong();
                    compareObj = eapli.exemplo.infrastructure.persistence.PersistenceContext.repositories().aircraftModels()
                            .ofIdentity(modelId)
                            .orElseThrow(() -> new IllegalArgumentException("Aircraft Model not found: " + modelId));
                } else if (type == 2) {
                    compareObj = data.get("compare").asText();
                } else if (type == 3) {
                    compareObj = data.get("compare").asInt();
                }
                
                result = ctrl.ListCompanyFleet(iataCode, type, compareObj);
            } else {
                result = ctrl.ListCompanyFleet(iataCode);
            }

            final ArrayNode fleet = MAPPER.createArrayNode();
            for (final Aircraft a : result.getValue()) {
                final ObjectNode node = MAPPER.createObjectNode();
                node.put("registration", a.registration().toString());
                node.put("status", a.status().toString());
                node.put("company", a.company().identity().toString());
                fleet.add(node);
            }

            final ObjectNode responseData = MAPPER.createObjectNode();
            responseData.put("count", result.getValue().size());
            responseData.set("fleet", fleet);

            return TcpResponse.ok(result.getKey(), responseData);
        } catch (final IllegalArgumentException e) {
            return TcpResponse.error(e.getMessage());
        } catch (final Exception e) {
            return TcpResponse.error("Internal error: " + e.getMessage());
        }
    }
}
