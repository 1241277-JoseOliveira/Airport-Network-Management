package eapli.exemplo.flightplanmanagement.application;

import eapli.exemplo.airportmanagement.domain.Airport;
import eapli.exemplo.airportmanagement.domain.IataCode;
import eapli.exemplo.airportmanagement.repositories.AirportRepository;
import eapli.exemplo.flightplanmanagement.domain.FlightDesignator;
import eapli.exemplo.flightplanmanagement.domain.FlightPlan;
import eapli.exemplo.flightplanmanagement.repositories.FlightPlanRepository;
import eapli.exemplo.infrastructure.persistence.PersistenceContext;
import eapli.exemplo.infrastructure.persistence.RepositoryFactory;
import eapli.exemplo.usermanagement.domain.AlSafeRoles;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;
import eapli.framework.infrastructure.authz.application.UserSession;
import eapli.framework.infrastructure.authz.domain.model.Username;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.File;
import java.io.FileWriter;
import java.util.Collections;
import java.util.List;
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

    /** DSL válido reutilizado em vários testes */
    private static final String VALID_DSL =
            "FLIGHT TP1234\n" +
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
            "END_LEG\n";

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

            doNothing().when(authzMock).ensureAuthenticatedUserHasAnyOf(AlSafeRoles.PILOT);
            when(airportRepoMock.ofIdentity(any())).thenReturn(Optional.of(mock(Airport.class)));

            // findAll() devolve lista vazia — designador TP1234 ainda não existe
            when(flightPlanRepoMock.findAll()).thenReturn(Collections.emptyList());

            FlightPlan mockFlightPlan = mock(FlightPlan.class);
            when(flightPlanRepoMock.save(any(FlightPlan.class))).thenReturn(mockFlightPlan);

            File tempFile = File.createTempFile("valid_flight_plan", ".txt");
            tempFile.deleteOnExit();
            try (FileWriter writer = new FileWriter(tempFile)) {
                writer.write(VALID_DSL);
            }

            UserSession sessionMock = mock(UserSession.class);
            SystemUser userMock = mock(SystemUser.class);
            when(authzMock.session()).thenReturn(Optional.of(sessionMock));
            when(sessionMock.authenticatedUser()).thenReturn(userMock);
            when(userMock.username()).thenReturn(Username.valueOf("pilot1"));

            // Act
            FlightPlan result = controller.importFlightPlan(tempFile.getAbsolutePath(), "CS-TPA");

            // Assert
            assertNotNull(result);
            verify(authzMock, times(1)).ensureAuthenticatedUserHasAnyOf(AlSafeRoles.PILOT);
            verify(flightPlanRepoMock, times(1)).save(any(FlightPlan.class));
        }
    }

    @Test
    void ensureSaveIsNotInvokedForInvalidFlightPlan() throws Exception {
        // Arrange — ficheiro sintaticamente inválido (falta TYPE, ROUTE e LEG obrigatórios)
        try (MockedStatic<AuthzRegistry> authzStatic = mockStatic(AuthzRegistry.class);
             MockedStatic<PersistenceContext> persistenceStatic = mockStatic(PersistenceContext.class)) {

            authzStatic.when(AuthzRegistry::authorizationService).thenReturn(authzMock);
            persistenceStatic.when(PersistenceContext::repositories).thenReturn(repoFactoryMock);
            when(repoFactoryMock.flightPlans()).thenReturn(flightPlanRepoMock);
            when(repoFactoryMock.airports()).thenReturn(airportRepoMock);

            ImportFlightPlanController controller = new ImportFlightPlanController();

            doNothing().when(authzMock).ensureAuthenticatedUserHasAnyOf(AlSafeRoles.PILOT);

            File tempFile = File.createTempFile("invalid_flight_plan", ".txt");
            tempFile.deleteOnExit();
            try (FileWriter writer = new FileWriter(tempFile)) {
                writer.write("FLIGHT TP1234\n" +
                        "DEPARTURE OPO 2025-12-01 08:30\n" +
                        "ARRIVAL LIS 2025-12-01 09:45\n\n");
            }

            UserSession sessionMock = mock(UserSession.class);
            SystemUser userMock = mock(SystemUser.class);
            when(authzMock.session()).thenReturn(Optional.of(sessionMock));
            when(sessionMock.authenticatedUser()).thenReturn(userMock);
            when(userMock.username()).thenReturn(Username.valueOf("pilot1"));

            // Act & Assert — com a unificação de ErrorListeners (Correcção 3 da sessão anterior),
            // o controller lança IllegalArgumentException (e não ParseCancellationException)
            assertThrows(IllegalArgumentException.class, () ->
                    controller.importFlightPlan(tempFile.getAbsolutePath(), "CS-TPA"));

            // Verify that save() was never invoked
            verify(flightPlanRepoMock, never()).save(any(FlightPlan.class));
        }
    }

    @Test
    void ensureExceptionIsThrownForDuplicateFlightDesignator() throws Exception {
        // Arrange — simular que TP1234 já existe no repositório
        try (MockedStatic<AuthzRegistry> authzStatic = mockStatic(AuthzRegistry.class);
             MockedStatic<PersistenceContext> persistenceStatic = mockStatic(PersistenceContext.class)) {

            authzStatic.when(AuthzRegistry::authorizationService).thenReturn(authzMock);
            persistenceStatic.when(PersistenceContext::repositories).thenReturn(repoFactoryMock);
            when(repoFactoryMock.flightPlans()).thenReturn(flightPlanRepoMock);
            when(repoFactoryMock.airports()).thenReturn(airportRepoMock);

            ImportFlightPlanController controller = new ImportFlightPlanController();

            doNothing().when(authzMock).ensureAuthenticatedUserHasAnyOf(AlSafeRoles.PILOT);
            when(airportRepoMock.ofIdentity(any())).thenReturn(Optional.of(mock(Airport.class)));

            // Simular plano existente com o mesmo designador
            FlightPlan existingPlan = mock(FlightPlan.class);
            FlightDesignator existingDesignator = new FlightDesignator("TP1234");
            when(existingPlan.flightDesignator()).thenReturn(existingDesignator);
            when(flightPlanRepoMock.findAll()).thenReturn(List.of(existingPlan));

            File tempFile = File.createTempFile("duplicate_flight_plan", ".txt");
            tempFile.deleteOnExit();
            try (FileWriter writer = new FileWriter(tempFile)) {
                writer.write(VALID_DSL);
            }

            UserSession sessionMock = mock(UserSession.class);
            SystemUser userMock = mock(SystemUser.class);
            when(authzMock.session()).thenReturn(Optional.of(sessionMock));
            when(sessionMock.authenticatedUser()).thenReturn(userMock);
            when(userMock.username()).thenReturn(Username.valueOf("pilot1"));

            // Act & Assert
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                    controller.importFlightPlan(tempFile.getAbsolutePath(), "CS-TPA"));

            assertTrue(ex.getMessage().contains("already exists"),
                    "Exception message should contain 'already exists'. Was: " + ex.getMessage());
            verify(flightPlanRepoMock, never()).save(any(FlightPlan.class));
        }
    }

    @Test
    void ensureExceptionContainsSemanticErrorTagForSemanticViolations() throws Exception {
        // Arrange — tipo de voo inválido e aeroportos inexistentes → erros semânticos acumulados
        try (MockedStatic<AuthzRegistry> authzStatic = mockStatic(AuthzRegistry.class);
             MockedStatic<PersistenceContext> persistenceStatic = mockStatic(PersistenceContext.class)) {

            authzStatic.when(AuthzRegistry::authorizationService).thenReturn(authzMock);
            persistenceStatic.when(PersistenceContext::repositories).thenReturn(repoFactoryMock);
            when(repoFactoryMock.flightPlans()).thenReturn(flightPlanRepoMock);
            when(repoFactoryMock.airports()).thenReturn(airportRepoMock);

            ImportFlightPlanController controller = new ImportFlightPlanController();

            doNothing().when(authzMock).ensureAuthenticatedUserHasAnyOf(AlSafeRoles.PILOT);
            // Simular aeroportos não existentes na BD
            when(airportRepoMock.ofIdentity(any())).thenReturn(Optional.empty());

            File tempFile = File.createTempFile("semantic_error_plan", ".txt");
            tempFile.deleteOnExit();
            try (FileWriter writer = new FileWriter(tempFile)) {
                writer.write("FLIGHT TP9999\n" +
                        "TYPE INVALIDO\n" +
                        "ROUTE TP12\n" +
                        "DEPARTURE XXX 2025-12-01 08:30\n" +
                        "ARRIVAL YYY 2025-12-01 09:45\n\n" +
                        "LEG 1\n" +
                        "  FROM XXX\n" +
                        "  TO YYY\n" +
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

            UserSession sessionMock = mock(UserSession.class);
            SystemUser userMock = mock(SystemUser.class);
            when(authzMock.session()).thenReturn(Optional.of(sessionMock));
            when(sessionMock.authenticatedUser()).thenReturn(userMock);
            when(userMock.username()).thenReturn(Username.valueOf("pilot1"));

            // Act & Assert
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                    controller.importFlightPlan(tempFile.getAbsolutePath(), "CS-TPA"));

            assertTrue(ex.getMessage().contains("[Semantic Error]"),
                    "Exception message should contain '[Semantic Error]'. Was: " + ex.getMessage());
            verify(flightPlanRepoMock, never()).save(any(FlightPlan.class));
        }
    }
}
