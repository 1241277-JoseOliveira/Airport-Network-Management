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

    private final AuthorizationService authz;
    private final FlightRouteRepository repository;

    public CreateFlightRouteController()
    {
        authz = AuthzRegistry.authorizationService();
        repository = PersistenceContext.repositories().flightRoutes();
    }

    public CreateFlightRouteController(AuthorizationService authz,FlightRouteRepository repository) {
        this.authz = authz;
        this.repository = repository;
    }

    public FlightRoute registerFlightRoute(RouteDesignator designator, Airport startAirport, Airport endAirport){

        authz.ensureAuthenticatedUserHasAnyOf(AlSafeRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR);

        FlightRoute route = new FlightRoute(designator, startAirport, endAirport);

        return repository.save(route);
    }
}