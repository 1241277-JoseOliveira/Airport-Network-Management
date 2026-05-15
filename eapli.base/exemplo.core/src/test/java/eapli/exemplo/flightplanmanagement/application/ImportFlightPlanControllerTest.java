package eapli.exemplo.flightplanmanagement.application;

import eapli.exemplo.airportmanagement.repositories.AirportRepository;
import eapli.exemplo.flightplanmanagement.domain.FlightPlan;
import eapli.exemplo.flightplanmanagement.repositories.FlightPlanRepository;
import eapli.exemplo.usermanagement.domain.AlSafeRoles;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import eapli.exemplo.infrastructure.persistence.PersistenceContext;
import eapli.exemplo.infrastructure.persistence.RepositoryFactory;
import org.mockito.MockedStatic;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ImportFlightPlanControllerTest {

    @Mock
    private AuthorizationService authzMock;

    @Mock
    private FlightPlanRepository flightPlanRepoMock;

    @Mock
    private AirportRepository airportRepoMock;

    @Mock
    private RepositoryFactory repoFactoryMock;

    @Test
    void ensureSaveIsInvokedForValidFlightPlan() throws Exception {
        // Arrange
        try (MockedStatic<AuthzRegistry> authzStatic = mockStatic(AuthzRegistry.class);
             MockedStatic<PersistenceContext> persistenceStatic = mockStatic(PersistenceContext.class)) {

            authzStatic.when(AuthzRegistry::authorizationService).thenReturn(authzMock);
            persistenceStatic.when(PersistenceContext::repositories).thenReturn(repoFactoryMock);
            
            when(repoFactoryMock.flightPlans()).thenReturn(flightPlanRepoMock);
            when(repoFactoryMock.airports()).thenReturn(airportRepoMock);

            // Instantiate controller AFTER static mocks are configured
            ImportFlightPlanController controller = new ImportFlightPlanController();
        // Mock authorization
        doNothing().when(authzMock).ensureAuthenticatedUserHasAnyOf(AlSafeRoles.PILOT);

        // Mock airport repository so semantic validation passes
        when(airportRepoMock.ofIdentity(any())).thenReturn(Optional.of(mock(eapli.exemplo.airportmanagement.domain.Airport.class)));

        // Mock flight plan repository
        FlightPlan mockFlightPlan = mock(FlightPlan.class);
        when(flightPlanRepoMock.save(any(FlightPlan.class))).thenReturn(mockFlightPlan);

        // Create a temporary valid DSL file
        File tempFile = File.createTempFile("valid_flight_plan", ".txt");
        tempFile.deleteOnExit();
        try (FileWriter writer = new FileWriter(tempFile)) {
            writer.write("FLIGHT TP1234\n" +
                    "TYPE regular\n" +
                    "ROUTE TP12\n" +
                    "DEPARTURE OPO 2025-12-01 08:30\n" +
                    "ARRIVAL LIS 2025-12-01 09:45\n\n" +
                    "LEG 1\n" +
                    "  FROM OPO\n" +
                    "  TO LIS\n" +
                    "  DEPARTURE_TIME 08:30\n" +
                    "  ARRIVAL_TIME 09:45\n" +
                    "  FUEL 4500.0\n" +
                    "  SEGMENT\n" +
                    "    START 41.2370 -8.6700\n" +
                    "    END 40.2000 -8.2000\n" +
                    "    ALTITUDE 35000 WIDTH 5000\n" +
                    "    WIND 270 15.0\n" +
                    "  END_SEGMENT\n" +
                    "END_LEG\n");
        }

        // Act
        FlightPlan result = controller.importFlightPlan(tempFile.getAbsolutePath());

        // Assert
        assertNotNull(result);
        verify(authzMock, times(1)).ensureAuthenticatedUserHasAnyOf(AlSafeRoles.PILOT);
        verify(flightPlanRepoMock, times(1)).save(any(FlightPlan.class));
        }
    }

    @Test
    void ensureSaveIsNotInvokedForInvalidFlightPlan() throws Exception {
        // Arrange
        try (MockedStatic<AuthzRegistry> authzStatic = mockStatic(AuthzRegistry.class);
             MockedStatic<PersistenceContext> persistenceStatic = mockStatic(PersistenceContext.class)) {

            authzStatic.when(AuthzRegistry::authorizationService).thenReturn(authzMock);
            persistenceStatic.when(PersistenceContext::repositories).thenReturn(repoFactoryMock);
            when(repoFactoryMock.flightPlans()).thenReturn(flightPlanRepoMock);
            when(repoFactoryMock.airports()).thenReturn(airportRepoMock);

            ImportFlightPlanController controller = new ImportFlightPlanController();
            
            // Mock authorization
            doNothing().when(authzMock).ensureAuthenticatedUserHasAnyOf(AlSafeRoles.PILOT);

            // Create a temporary invalid DSL file
            File tempFile = File.createTempFile("invalid_flight_plan", ".txt");
            tempFile.deleteOnExit();
            try (FileWriter writer = new FileWriter(tempFile)) {
                writer.write("FLIGHT TP1234\n" +
                        "DEPARTURE OPO 2025-12-01 08:30\n" +
                        "ARRIVAL LIS 2025-12-01 09:45\n\n");
            }

            // Act & Assert
            assertThrows(org.antlr.v4.runtime.misc.ParseCancellationException.class, () -> {
                controller.importFlightPlan(tempFile.getAbsolutePath());
            });

            // Verify that save() was never invoked
            verify(flightPlanRepoMock, never()).save(any(FlightPlan.class));
        }
    }
}
