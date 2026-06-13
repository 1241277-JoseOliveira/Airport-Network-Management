package eapli.exemplo.flightplanmanagement.application;

import eapli.exemplo.flightplanmanagement.domain.FlightPlan;
import eapli.exemplo.flightplanmanagement.domain.FlightPlanStatus;
import eapli.exemplo.flightplanmanagement.domain.SimulationResult;
import eapli.exemplo.flightplanmanagement.repositories.FlightPlanRepository;
import eapli.exemplo.infrastructure.persistence.PersistenceContext;
import eapli.exemplo.infrastructure.persistence.RepositoryFactory;
import eapli.exemplo.usermanagement.domain.AlSafeRoles;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;
import java.lang.reflect.Field;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ValidateFlightPlanControllerTest {

    @Mock
    private AuthorizationService authzMock;

    @Mock
    private FlightPlanRepository flightPlanRepoMock;

    @Mock
    private RepositoryFactory repoFactoryMock;

    @Mock
    private CSimulatorService simulatorMock;

    @Test
    void ensureOnlyDraftPlansAreListed() throws Exception {
        try (MockedStatic<AuthzRegistry> authzStatic = mockStatic(AuthzRegistry.class);
             MockedStatic<PersistenceContext> persistenceStatic = mockStatic(PersistenceContext.class)) {

            authzStatic.when(AuthzRegistry::authorizationService).thenReturn(authzMock);
            persistenceStatic.when(PersistenceContext::repositories).thenReturn(repoFactoryMock);
            when(repoFactoryMock.flightPlans()).thenReturn(flightPlanRepoMock);

            ValidateFlightPlanController controller = new ValidateFlightPlanController();

            FlightPlan draftPlan = mock(FlightPlan.class);
            when(draftPlan.status()).thenReturn(FlightPlanStatus.DRAFT);

            FlightPlan validatedPlan = mock(FlightPlan.class);
            when(validatedPlan.status()).thenReturn(FlightPlanStatus.VALIDATED);

            when(flightPlanRepoMock.findAll()).thenReturn(Arrays.asList(draftPlan, validatedPlan));

            Iterable<FlightPlan> list = controller.listDraftFlightPlans();
            int count = 0;
            for (FlightPlan fp : list) {
                assertEquals(FlightPlanStatus.DRAFT, fp.status());
                count++;
            }
            assertEquals(1, count);
        }
    }

    @Test
    void ensureFlightPlanIsMarkedValidatedOnSuccess() throws Exception {
        try (MockedStatic<AuthzRegistry> authzStatic = mockStatic(AuthzRegistry.class);
             MockedStatic<PersistenceContext> persistenceStatic = mockStatic(PersistenceContext.class)) {

            authzStatic.when(AuthzRegistry::authorizationService).thenReturn(authzMock);
            persistenceStatic.when(PersistenceContext::repositories).thenReturn(repoFactoryMock);
            when(repoFactoryMock.flightPlans()).thenReturn(flightPlanRepoMock);

            ValidateFlightPlanController controller = new ValidateFlightPlanController();
            
            // Inject mock using reflection since we instantiate in constructor
            Field field = ValidateFlightPlanController.class.getDeclaredField("cSimulatorService");
            field.setAccessible(true);
            field.set(controller, simulatorMock);

            FlightPlan draftPlan = mock(FlightPlan.class);
            when(draftPlan.status()).thenReturn(FlightPlanStatus.DRAFT);

            SimulationResult successResult = SimulationResult.from("[Simulador] Simulação concluída. Violações detectadas: 0");
            when(simulatorMock.simulate(draftPlan)).thenReturn(successResult);

            SimulationResult result = controller.validateFlightPlan(draftPlan);

            assertTrue(result.passed());
            verify(draftPlan).markAsValidated();
            verify(flightPlanRepoMock).save(draftPlan);
        }
    }

    @Test
    void ensureFlightPlanRemainsInDraftOnFailure() throws Exception {
        try (MockedStatic<AuthzRegistry> authzStatic = mockStatic(AuthzRegistry.class);
             MockedStatic<PersistenceContext> persistenceStatic = mockStatic(PersistenceContext.class)) {

            authzStatic.when(AuthzRegistry::authorizationService).thenReturn(authzMock);
            persistenceStatic.when(PersistenceContext::repositories).thenReturn(repoFactoryMock);
            when(repoFactoryMock.flightPlans()).thenReturn(flightPlanRepoMock);

            ValidateFlightPlanController controller = new ValidateFlightPlanController();
            
            Field field = ValidateFlightPlanController.class.getDeclaredField("cSimulatorService");
            field.setAccessible(true);
            field.set(controller, simulatorMock);

            FlightPlan draftPlan = mock(FlightPlan.class);
            when(draftPlan.status()).thenReturn(FlightPlanStatus.DRAFT);

            SimulationResult failureResult = SimulationResult.from("[Simulador] Simulação concluída. Violações detectadas: 3");
            when(simulatorMock.simulate(draftPlan)).thenReturn(failureResult);

            SimulationResult result = controller.validateFlightPlan(draftPlan);

            assertFalse(result.passed());
            verify(draftPlan, never()).markAsValidated();
            verify(flightPlanRepoMock, never()).save(draftPlan);
        }
    }

    @Test
    void ensureBatchValidationSuccessMarksAllAsValidated() throws Exception {
        try (MockedStatic<AuthzRegistry> authzStatic = mockStatic(AuthzRegistry.class);
             MockedStatic<PersistenceContext> persistenceStatic = mockStatic(PersistenceContext.class)) {

            authzStatic.when(AuthzRegistry::authorizationService).thenReturn(authzMock);
            persistenceStatic.when(PersistenceContext::repositories).thenReturn(repoFactoryMock);
            when(repoFactoryMock.flightPlans()).thenReturn(flightPlanRepoMock);

            ValidateFlightPlanController controller = new ValidateFlightPlanController();
            
            Field field = ValidateFlightPlanController.class.getDeclaredField("cSimulatorService");
            field.setAccessible(true);
            field.set(controller, simulatorMock);

            FlightPlan plan1 = mock(FlightPlan.class);
            when(plan1.status()).thenReturn(FlightPlanStatus.DRAFT);
            
            FlightPlan plan2 = mock(FlightPlan.class);
            when(plan2.status()).thenReturn(FlightPlanStatus.DRAFT);

            List<FlightPlan> batch = Arrays.asList(plan1, plan2);

            SimulationResult successResult = SimulationResult.from("[Simulador] Simulação concluída. Violações detectadas: 0");
            when(simulatorMock.simulateBatch(batch)).thenReturn(successResult);

            SimulationResult result = controller.validateFlightPlansBatch(batch);

            assertTrue(result.passed());
            verify(plan1).markAsValidated();
            verify(flightPlanRepoMock).save(plan1);
            verify(plan2).markAsValidated();
            verify(flightPlanRepoMock).save(plan2);
        }
    }

    @Test
    void ensureBatchValidationFailureKeepsAllAsDraft() throws Exception {
        try (MockedStatic<AuthzRegistry> authzStatic = mockStatic(AuthzRegistry.class);
             MockedStatic<PersistenceContext> persistenceStatic = mockStatic(PersistenceContext.class)) {

            authzStatic.when(AuthzRegistry::authorizationService).thenReturn(authzMock);
            persistenceStatic.when(PersistenceContext::repositories).thenReturn(repoFactoryMock);
            when(repoFactoryMock.flightPlans()).thenReturn(flightPlanRepoMock);

            ValidateFlightPlanController controller = new ValidateFlightPlanController();
            
            Field field = ValidateFlightPlanController.class.getDeclaredField("cSimulatorService");
            field.setAccessible(true);
            field.set(controller, simulatorMock);

            FlightPlan plan1 = mock(FlightPlan.class);
            when(plan1.status()).thenReturn(FlightPlanStatus.DRAFT);
            
            FlightPlan plan2 = mock(FlightPlan.class);
            when(plan2.status()).thenReturn(FlightPlanStatus.DRAFT);

            List<FlightPlan> batch = Arrays.asList(plan1, plan2);

            // Simulate severe error in batch
            SimulationResult failureResult = SimulationResult.from("[Simulador] CRITICAL: Collision detected between flights.");
            when(simulatorMock.simulateBatch(batch)).thenReturn(failureResult);

            SimulationResult result = controller.validateFlightPlansBatch(batch);

            assertFalse(result.passed());
            verify(plan1, never()).markAsValidated();
            verify(flightPlanRepoMock, never()).save(plan1);
            verify(plan2, never()).markAsValidated();
            verify(flightPlanRepoMock, never()).save(plan2);
        }
    }
}
