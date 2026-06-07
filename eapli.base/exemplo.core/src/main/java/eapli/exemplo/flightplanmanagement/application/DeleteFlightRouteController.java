package eapli.exemplo.flightplanmanagement.application;

import eapli.exemplo.aircontrolarea.domain.AirControlArea;
import eapli.exemplo.airportmanagement.domain.Airport;
import eapli.exemplo.flightmanagement.domain.Flight;
import eapli.exemplo.flightmanagement.repositories.FlightRepository;
import eapli.exemplo.flightplanmanagement.domain.FlightRoute;
import eapli.exemplo.flightplanmanagement.domain.RouteDesignator;
import eapli.exemplo.flightplanmanagement.repositories.FlightRouteRepository;
import eapli.exemplo.infrastructure.persistence.PersistenceContext;
import eapli.exemplo.usermanagement.domain.AlSafeRoles;
import eapli.framework.application.UseCaseController;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@UseCaseController
public class DeleteFlightRouteController {
    private final AuthorizationService authz = AuthzRegistry.authorizationService();
    private final FlightRouteRepository repository =
            PersistenceContext.repositories().flightRoutes();
    private final FlightRepository flightRepository =
            PersistenceContext.repositories().flights();

    public int deleteFlightRoute(LocalDateTime dateTime){
        authz.ensureAuthenticatedUserHasAnyOf(AlSafeRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR);
        Iterable<FlightRoute> routes = repository.findAll();
        Iterable<Flight> flights = flightRepository.findAll();
        int deletedRoutes = 0;

        for(FlightRoute route : routes)
        {
            boolean deleteRoute = true;

            for(Flight flight : flights)
            {
                if(deleteRoute && flight.flightRoute().equals(route) && flight.scheduledDeparture().isAfter(dateTime))
                    deleteRoute = false;
            }

            if(deleteRoute)
            {
                repository.remove(route);
                deletedRoutes++;
            }
        }

        return deletedRoutes;
    }
}