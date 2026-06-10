package eapli.exemplo.flightmanagement.application;

import eapli.exemplo.flightmanagement.domain.Flight;
import eapli.exemplo.flightmanagement.repositories.FlightRepository;
import eapli.exemplo.flightplanmanagement.application.DeleteFlightRouteController;
import eapli.exemplo.flightplanmanagement.domain.FlightRoute;
import eapli.exemplo.flightplanmanagement.repositories.FlightRouteRepository;
import eapli.exemplo.infrastructure.persistence.PersistenceContext;
import eapli.exemplo.infrastructure.persistence.RepositoryFactory;
import eapli.exemplo.usermanagement.domain.AlSafeRoles;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

class DeleteFlightRouteControllerTest {

    private FlightRouteRepository flightRouteRepository;
    private FlightRepository flightRepository;
    private AuthorizationService authorizationService;
    private RepositoryFactory repositoryFactory;

    private DeleteFlightRouteController controller;

    @BeforeEach
    void setUp() {
        flightRouteRepository = mock(FlightRouteRepository.class);
        flightRepository = mock(FlightRepository.class);
        authorizationService = mock(AuthorizationService.class);
        repositoryFactory = mock(RepositoryFactory.class);
    }

    @Test
    void ensureDeletesRouteWhenNoFutureFlightsExist() {
        FlightRoute route = mock(FlightRoute.class);

        LocalDateTime limitDate = LocalDateTime.of(2025, 1, 1, 0, 0);

        when(repositoryFactory.flightRoutes()).thenReturn(flightRouteRepository);
        when(repositoryFactory.flights()).thenReturn(flightRepository);

        when(flightRouteRepository.findAll()).thenReturn(List.of(route));
        when(flightRepository.findAll()).thenReturn(List.of());

        try (MockedStatic<AuthzRegistry> authzMock = mockStatic(AuthzRegistry.class);

        MockedStatic<PersistenceContext> persistenceMock = mockStatic(PersistenceContext.class)) {
            authzMock.when(AuthzRegistry::authorizationService).thenReturn(authorizationService);

            persistenceMock.when(PersistenceContext::repositories).thenReturn(repositoryFactory);

            controller = new DeleteFlightRouteController();

            int result = controller.deleteFlightRoute(limitDate);

            assertEquals(1, result);
            verify(flightRouteRepository).remove(route);
            verify(authorizationService).ensureAuthenticatedUserHasAnyOf(AlSafeRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR);
        }
    }

    @Test
    void ensureDoesNotDeleteRouteWhenFutureFlightExists() {
        FlightRoute route = mock(FlightRoute.class);
        Flight flight = mock(Flight.class);

        LocalDateTime limitDate = LocalDateTime.of(2025, 1, 1, 0, 0);
        LocalDateTime futureDeparture = limitDate.plusDays(1);

        when(repositoryFactory.flightRoutes()).thenReturn(flightRouteRepository);
        when(repositoryFactory.flights()).thenReturn(flightRepository);

        when(flightRouteRepository.findAll()).thenReturn(List.of(route));
        when(flightRepository.findAll()).thenReturn(List.of(flight));

        when(flight.flightRoute()).thenReturn(route);
        when(flight.scheduledDeparture()).thenReturn(futureDeparture);

        try (MockedStatic<AuthzRegistry> authzMock = mockStatic(AuthzRegistry.class);
             MockedStatic<PersistenceContext> persistenceMock = mockStatic(PersistenceContext.class)) {

            authzMock.when(AuthzRegistry::authorizationService).thenReturn(authorizationService);

            persistenceMock.when(PersistenceContext::repositories).thenReturn(repositoryFactory);

            controller = new DeleteFlightRouteController();

            int result = controller.deleteFlightRoute(limitDate);

            assertEquals(0, result);
            verify(flightRouteRepository, never()).remove(any());
        }
    }

    @Test
    void ensureDeletesOnlyRoutesWithoutFutureFlights() {
        FlightRoute deletableRoute = mock(FlightRoute.class);
        FlightRoute protectedRoute = mock(FlightRoute.class);

        Flight futureFlight = mock(Flight.class);

        LocalDateTime limitDate = LocalDateTime.of(2025, 1, 1, 0, 0);

        when(repositoryFactory.flightRoutes()).thenReturn(flightRouteRepository);
        when(repositoryFactory.flights()).thenReturn(flightRepository);

        when(flightRouteRepository.findAll()).thenReturn(List.of(deletableRoute, protectedRoute));

        when(flightRepository.findAll()).thenReturn(List.of(futureFlight));

        when(futureFlight.flightRoute()).thenReturn(protectedRoute);
        when(futureFlight.scheduledDeparture()).thenReturn(limitDate.plusDays(5));

        try (MockedStatic<AuthzRegistry> authzMock = mockStatic(AuthzRegistry.class);
             MockedStatic<PersistenceContext> persistenceMock = mockStatic(PersistenceContext.class)) {

            authzMock.when(AuthzRegistry::authorizationService).thenReturn(authorizationService);

            persistenceMock.when(PersistenceContext::repositories).thenReturn(repositoryFactory);

            controller = new DeleteFlightRouteController();

            int result = controller.deleteFlightRoute(limitDate);

            assertEquals(1, result);

            verify(flightRouteRepository).remove(deletableRoute);
            verify(flightRouteRepository, never()).remove(protectedRoute);
        }
    }
}