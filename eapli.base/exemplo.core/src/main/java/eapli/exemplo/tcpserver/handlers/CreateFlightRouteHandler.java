package eapli.exemplo.tcpserver.handlers;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import eapli.exemplo.airportmanagement.domain.IataCode;
import eapli.exemplo.airportmanagement.repositories.AirportRepository;
import eapli.exemplo.flightplanmanagement.application.CreateFlightRouteController;
import eapli.exemplo.flightplanmanagement.domain.FlightRoute;
import eapli.exemplo.flightplanmanagement.domain.RouteDesignator;
import eapli.exemplo.infrastructure.persistence.PersistenceContext;
import eapli.exemplo.tcpserver.protocol.TcpRequest;
import eapli.exemplo.tcpserver.protocol.TcpResponse;
import eapli.exemplo.tcpserver.session.SessionManager;

/**
 * Handles {@code CREATE_ROUTE} requests.
 *
 * <p>Required data fields:
 * <ul>
 *   <li>{@code designator} — route code (e.g. {@code TP1234})</li>
 *   <li>{@code originIata} — IATA code of the origin airport</li>
 *   <li>{@code destIata} — IATA code of the destination airport</li>
 * </ul>
 * </p>
 *
 * <p>Required role: {@code AIR_TRANSPORT_COMPANY_COLLABORATOR}.</p>
 */
public class CreateFlightRouteHandler {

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
                || !data.has("designator")
                || !data.has("originIata")
                || !data.has("destIata")) {
            return TcpResponse.error("Missing fields: 'designator', 'originIata', 'destIata'");
        }

        final String designatorStr = data.get("designator").asText().trim();
        final String originIataStr = data.get("originIata").asText().trim();
        final String destIataStr   = data.get("destIata").asText().trim();

        if (designatorStr.isBlank() || originIataStr.isBlank() || destIataStr.isBlank()) {
            return TcpResponse.error("Fields 'designator', 'originIata', 'destIata' must not be empty");
        }

        // 3. Execute use case
        try {
            final AirportRepository airportRepo = PersistenceContext.repositories().airports();

            final var originAirport = airportRepo
                    .ofIdentity(new IataCode(originIataStr))
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Airport not found: " + originIataStr));

            final var destAirport = airportRepo
                    .ofIdentity(new IataCode(destIataStr))
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Airport not found: " + destIataStr));

            final CreateFlightRouteController ctrl = new CreateFlightRouteController();
            final FlightRoute route = ctrl.registerFlightRoute(
                    new RouteDesignator(designatorStr),
                    originAirport,
                    destAirport
            );

            final ObjectNode responseData = MAPPER.createObjectNode();
            responseData.put("designator", route.getDesignator().toString());
            responseData.put("origin",     originAirport.toString());
            responseData.put("destination", destAirport.toString());

            return TcpResponse.ok("Flight route '" + designatorStr + "' created successfully.", responseData);

        } catch (final IllegalArgumentException e) {
            return TcpResponse.error(e.getMessage());
        } catch (final Exception e) {
            return TcpResponse.error("Internal error: " + e.getMessage());
        }
    }
}
