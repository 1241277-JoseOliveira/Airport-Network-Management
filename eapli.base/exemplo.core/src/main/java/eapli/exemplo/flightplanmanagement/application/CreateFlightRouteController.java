package eapli.exemplo.flightplanmanagement.application;

import eapli.exemplo.aircontrolarea.domain.AirControlArea;
import eapli.exemplo.airportmanagement.domain.Airport;
import eapli.exemplo.flightplanmanagement.domain.FlightRoute;
import eapli.exemplo.flightplanmanagement.domain.RouteDesignator;
import eapli.exemplo.flightplanmanagement.repositories.FlightRouteRepository;
import eapli.exemplo.infrastructure.persistence.PersistenceContext;
import eapli.exemplo.usermanagement.domain.AlSafeRoles;
import eapli.framework.application.UseCaseController;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;

import java.util.List;

@UseCaseController
public class CreateFlightRouteController {
    private final AuthorizationService authz = AuthzRegistry.authorizationService();
    private final FlightRouteRepository repository =
            PersistenceContext.repositories().flightRoutes();

    public FlightRoute registerFlightRoute(RouteDesignator designator, Airport startAirport, Airport endAirport){

        authz.ensureAuthenticatedUserHasAnyOf(AlSafeRoles.BACKOFFICE_OPERATOR, AlSafeRoles.POWER_USER);

        FlightRoute route = new FlightRoute(designator, startAirport, endAirport);

        return repository.save(route);
    }
}
