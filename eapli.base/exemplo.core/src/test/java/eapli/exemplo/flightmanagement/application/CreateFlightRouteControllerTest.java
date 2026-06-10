package eapli.exemplo.flightmanagement.application;

import eapli.exemplo.airportmanagement.domain.Airport;
import eapli.exemplo.flightplanmanagement.domain.FlightRoute;
import eapli.exemplo.flightplanmanagement.domain.RouteDesignator;
import eapli.exemplo.flightplanmanagement.application.CreateFlightRouteController;
import eapli.exemplo.flightplanmanagement.repositories.FlightRouteRepository;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CreateFlightRouteControllerTest {

    @Mock
    private AuthorizationService authz;

    @Mock
    private FlightRouteRepository repository;

    @Mock
    private RouteDesignator designator;

    @Mock
    private Airport startAirport;

    @Mock
    private Airport endAirport;

    @InjectMocks
    private CreateFlightRouteController controller;

    @Test
    void registerFlightRouteCreatesAndSavesRoute() {

        FlightRoute route = new FlightRoute(designator, startAirport, endAirport);

        when(repository.save(any(FlightRoute.class))).thenReturn(route);

        FlightRoute result = controller.registerFlightRoute(designator, startAirport, endAirport);

        verify(authz).ensureAuthenticatedUserHasAnyOf(any());
        verify(repository).save(any(FlightRoute.class));

        assertSame(route, result);
    }
}