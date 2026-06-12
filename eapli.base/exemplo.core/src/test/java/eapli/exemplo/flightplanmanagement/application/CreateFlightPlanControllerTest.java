package eapli.exemplo.flightplanmanagement.application;

import eapli.exemplo.flightplanmanagement.domain.FlightDesignator;
import eapli.exemplo.flightplanmanagement.domain.FlightPlan;
import eapli.exemplo.flightplanmanagement.repositories.FlightPlanRepository;
import eapli.exemplo.infrastructure.persistence.PersistenceContext;
import eapli.exemplo.infrastructure.persistence.RepositoryFactory;
import eapli.framework.infrastructure.authz.application.UserSession;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;
import eapli.framework.infrastructure.authz.domain.model.Username;
import eapli.exemplo.usermanagement.domain.AlSafeRoles;
import java.util.Optional;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CreateFlightPlanControllerTest {

    @Mock
    private AuthorizationService authzMock;

    @Mock
    private FlightPlanRepository flightPlanRepoMock;

    @Mock
    private RepositoryFactory repoFactoryMock;

    @Test
    void ensureFlightPlanIsCreatedWithValidData() {
        try (MockedStatic<AuthzRegistry> authzStatic = mockStatic(AuthzRegistry.class);
             MockedStatic<PersistenceContext> persistenceStatic = mockStatic(PersistenceContext.class)) {

            authzStatic.when(AuthzRegistry::authorizationService).thenReturn(authzMock);
            persistenceStatic.when(PersistenceContext::repositories).thenReturn(repoFactoryMock);
            when(repoFactoryMock.flightPlans()).thenReturn(flightPlanRepoMock);

            UserSession sessionMock = mock(UserSession.class);
            SystemUser userMock = mock(SystemUser.class);
            when(authzMock.session()).thenReturn(Optional.of(sessionMock));
            when(sessionMock.authenticatedUser()).thenReturn(userMock);
            when(userMock.username()).thenReturn(Username.valueOf("pilot1"));
            
            CreateFlightPlanController controller = new CreateFlightPlanController();
            doNothing().when(authzMock).ensureAuthenticatedUserHasAnyOf(AlSafeRoles.PILOT);
            when(flightPlanRepoMock.findAll()).thenReturn(Collections.emptyList());

            FlightPlan mockFlightPlan = mock(FlightPlan.class);
            when(flightPlanRepoMock.save(any(FlightPlan.class))).thenReturn(mockFlightPlan);

            controller.startFlightPlan("TP1234", "REGULAR", "TP12", "OPO", "2025-12-01", "08:30", "LIS", "2025-12-01", "09:45", "CS-TPA");
            controller.startLeg(1, "OPO", "LIS", "08:30", "09:45", 4500.0);
            controller.addSegment(41.2370, -8.6700, 40.2000, -8.2000, 35000, 5000, 270, 15.0);
            controller.endLeg();
            
            FlightPlan result = controller.build();

            assertNotNull(result);
            verify(authzMock, times(1)).ensureAuthenticatedUserHasAnyOf(AlSafeRoles.PILOT);
            verify(flightPlanRepoMock, times(1)).save(any(FlightPlan.class));
        }
    }

    @Test
    void ensureExceptionIsThrownForDuplicateDesignator() {
        try (MockedStatic<AuthzRegistry> authzStatic = mockStatic(AuthzRegistry.class);
             MockedStatic<PersistenceContext> persistenceStatic = mockStatic(PersistenceContext.class)) {

            authzStatic.when(AuthzRegistry::authorizationService).thenReturn(authzMock);
            persistenceStatic.when(PersistenceContext::repositories).thenReturn(repoFactoryMock);
            when(repoFactoryMock.flightPlans()).thenReturn(flightPlanRepoMock);

            UserSession sessionMock = mock(UserSession.class);
            SystemUser userMock = mock(SystemUser.class);
            when(authzMock.session()).thenReturn(Optional.of(sessionMock));
            when(sessionMock.authenticatedUser()).thenReturn(userMock);
            when(userMock.username()).thenReturn(Username.valueOf("pilot1"));
            
            CreateFlightPlanController controller = new CreateFlightPlanController();
            doNothing().when(authzMock).ensureAuthenticatedUserHasAnyOf(AlSafeRoles.PILOT);

            FlightPlan existingPlan = mock(FlightPlan.class);
            when(existingPlan.flightDesignator()).thenReturn(new FlightDesignator("TP1234"));
            when(flightPlanRepoMock.findAll()).thenReturn(List.of(existingPlan));

            controller.startFlightPlan("TP1234", "REGULAR", "TP12", "OPO", "2025-12-01", "08:30", "LIS", "2025-12-01", "09:45", "CS-TPA");
            controller.startLeg(1, "OPO", "LIS", "08:30", "09:45", 4500.0);
            controller.addSegment(41.2370, -8.6700, 40.2000, -8.2000, 35000, 5000, 270, 15.0);
            controller.endLeg();

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, controller::build);
            assertTrue(ex.getMessage().contains("already exists"));
            verify(flightPlanRepoMock, never()).save(any(FlightPlan.class));
        }
    }

    @Test
    void ensureExceptionIsThrownWhenBuildCalledWithoutLegs() {
        try (MockedStatic<AuthzRegistry> authzStatic = mockStatic(AuthzRegistry.class);
             MockedStatic<PersistenceContext> persistenceStatic = mockStatic(PersistenceContext.class)) {

            authzStatic.when(AuthzRegistry::authorizationService).thenReturn(authzMock);
            persistenceStatic.when(PersistenceContext::repositories).thenReturn(repoFactoryMock);
            when(repoFactoryMock.flightPlans()).thenReturn(flightPlanRepoMock);

            UserSession sessionMock = mock(UserSession.class);
            SystemUser userMock = mock(SystemUser.class);
            when(authzMock.session()).thenReturn(Optional.of(sessionMock));
            when(sessionMock.authenticatedUser()).thenReturn(userMock);
            when(userMock.username()).thenReturn(Username.valueOf("pilot1"));
            
            CreateFlightPlanController controller = new CreateFlightPlanController();
            doNothing().when(authzMock).ensureAuthenticatedUserHasAnyOf(AlSafeRoles.PILOT);
            when(flightPlanRepoMock.findAll()).thenReturn(Collections.emptyList());

            controller.startFlightPlan("TP1234", "REGULAR", "TP12", "OPO", "2025-12-01", "08:30", "LIS", "2025-12-01", "09:45", "CS-TPA");
            // No legs added

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, controller::build);
            // FlightPlan validates this
            assertNotNull(ex);
            verify(flightPlanRepoMock, never()).save(any(FlightPlan.class));
        }
    }

    @Test
    void ensureFlightPlanIsCreatedWithFlightProfile() {
        try (MockedStatic<AuthzRegistry> authzStatic = mockStatic(AuthzRegistry.class);
             MockedStatic<PersistenceContext> persistenceStatic = mockStatic(PersistenceContext.class)) {

            authzStatic.when(AuthzRegistry::authorizationService).thenReturn(authzMock);
            persistenceStatic.when(PersistenceContext::repositories).thenReturn(repoFactoryMock);
            when(repoFactoryMock.flightPlans()).thenReturn(flightPlanRepoMock);

            UserSession sessionMock = mock(UserSession.class);
            SystemUser userMock = mock(SystemUser.class);
            when(authzMock.session()).thenReturn(Optional.of(sessionMock));
            when(sessionMock.authenticatedUser()).thenReturn(userMock);
            when(userMock.username()).thenReturn(Username.valueOf("pilot1"));
            
            CreateFlightPlanController controller = new CreateFlightPlanController();
            doNothing().when(authzMock).ensureAuthenticatedUserHasAnyOf(AlSafeRoles.PILOT);
            when(flightPlanRepoMock.findAll()).thenReturn(Collections.emptyList());

            FlightPlan mockFlightPlan = mock(FlightPlan.class);
            when(flightPlanRepoMock.save(any(FlightPlan.class))).thenReturn(mockFlightPlan);

            controller.startFlightPlan("TP1234", "REGULAR", "TP12", "OPO", "2025-12-01", "08:30", "LIS", "2025-12-01", "09:45", "CS-TPA");
            controller.startLeg(1, "OPO", "LIS", "08:30", "09:45", 4500.0);
            controller.addSegment(41.2370, -8.6700, 40.2000, -8.2000, 35000, 5000, 270, 15.0);
            controller.addFlightProfile(250.0, 10000.0, 450.0, 200.0, 5000.0);
            controller.endLeg();
            
            FlightPlan result = controller.build();

            assertNotNull(result);
            verify(flightPlanRepoMock, times(1)).save(any(FlightPlan.class));
        }
    }
}
