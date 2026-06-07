package eapli.exemplo.tcpserver.handlers;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import eapli.exemplo.aircraftmanagement.application.AddAircraftController;
import eapli.exemplo.aircraftmanagement.domain.Aircraft;
import eapli.exemplo.aircraftmanagement.domain.AircraftModel;
import eapli.exemplo.aircraftmanagement.domain.OperationalStatus;
import eapli.exemplo.companymanagement.domain.AirTransportCompany;
import eapli.exemplo.companymanagement.domain.IataCode;
import eapli.exemplo.infrastructure.persistence.PersistenceContext;
import eapli.exemplo.tcpserver.protocol.TcpRequest;
import eapli.exemplo.tcpserver.protocol.TcpResponse;
import eapli.exemplo.tcpserver.session.SessionManager;

/**
 * Handles {@code ADD_AIRCRAFT} requests.
 *
 * <p>Required data fields:
 * <ul>
 *   <li>{@code regNumber} — Registration number (e.g., CS-TPA)</li>
 *   <li>{@code modelId} — ID of the AircraftModel</li>
 *   <li>{@code companyIata} — IATA code of the company</li>
 *   <li>{@code engine} — Selected engine model</li>
 *   <li>{@code firstClass} — Number of first class seats</li>
 *   <li>{@code businessClass} — Number of business class seats</li>
 *   <li>{@code economyClass} — Number of economy class seats</li>
 *   <li>{@code countryCode} — Registration country code</li>
 *   <li>{@code status} — OperationalStatus (e.g., ACTIVE, RETIRED)</li>
 * </ul>
 * </p>
 *
 * <p>Required role: {@code AIR_TRANSPORT_COMPANY_COLLABORATOR}.</p>
 */
public class AddAircraftHandler {

    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static final String REQUIRED_ROLE = "AIR_TRANSPORT_COMPANY_COLLABORATOR";

    public TcpResponse handle(final TcpRequest request) {
        // 1. Validate token and role
        final var maybeSession = SessionManager.getInstance().validate(request.token());
        if (maybeSession.isEmpty() || !REQUIRED_ROLE.equals(maybeSession.get().role())) {
            return TcpResponse.unauthorized();
        }

        final String username = maybeSession.get().username();

        // 2. Extract data
        final var data = request.data();
        if (data == null
                || !data.has("regNumber") || !data.has("modelId")
                || !data.has("companyIata") || !data.has("engine")
                || !data.has("firstClass") || !data.has("businessClass") || !data.has("economyClass")
                || !data.has("countryCode") || !data.has("status")) {
            return TcpResponse.error("Missing required fields.");
        }

        final String regNumber = data.get("regNumber").asText().trim();
        final Long modelId = data.get("modelId").asLong();
        final String companyIata = data.get("companyIata").asText().trim();
        final String engine = data.get("engine").asText().trim();
        final int firstClass = data.get("firstClass").asInt();
        final int businessClass = data.get("businessClass").asInt();
        final int economyClass = data.get("economyClass").asInt();
        final String countryCode = data.get("countryCode").asText().trim();
        final String statusStr = data.get("status").asText().trim();

        // 3. Resolve entities
        try {
            final AircraftModel model = PersistenceContext.repositories().aircraftModels()
                    .ofIdentity(modelId)
                    .orElseThrow(() -> new IllegalArgumentException("Aircraft Model not found: " + modelId));

            final AirTransportCompany company = PersistenceContext.repositories().companies()
                    .ofIdentity(new IataCode(companyIata))
                    .orElseThrow(() -> new IllegalArgumentException("Company not found: " + companyIata));

            final OperationalStatus status = OperationalStatus.valueOf(statusStr.toUpperCase());

            final AddAircraftController ctrl = new AddAircraftController();
            final Aircraft aircraft = ctrl.addAircraftForUser(username, regNumber, model, company, engine,
                    firstClass, businessClass, economyClass, countryCode, status);

            final ObjectNode responseData = MAPPER.createObjectNode();
            responseData.put("registration", aircraft.registration().toString());
            responseData.put("status", aircraft.status().toString());

            return TcpResponse.ok("Aircraft '" + regNumber + "' registered successfully.", responseData);

        } catch (IllegalArgumentException | IllegalStateException e) {
            return TcpResponse.error(e.getMessage());
        } catch (Exception e) {
            return TcpResponse.error("Internal error: " + e.getMessage());
        }
    }
}
