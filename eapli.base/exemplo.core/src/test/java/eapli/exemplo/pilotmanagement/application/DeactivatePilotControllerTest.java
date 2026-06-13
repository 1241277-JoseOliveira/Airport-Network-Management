package eapli.exemplo.pilotmanagement.application;

import eapli.exemplo.collaboratormanagement.repositories.CollaboratorRepository;
import eapli.exemplo.companymanagement.domain.IataCode;
import eapli.exemplo.flightplanmanagement.repositories.FlightPlanRepository;
import eapli.exemplo.pilotmanagement.domain.Pilot;
import eapli.exemplo.pilotmanagement.dto.PilotDTO;
import eapli.exemplo.pilotmanagement.repositories.PilotRepository;
import eapli.exemplo.usermanagement.domain.AlSafeRoles;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.domain.model.Username;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class DeactivatePilotControllerTest {

    @Mock private AuthorizationService authz;
    @Mock private PilotRepository pilotRepo;
    @Mock private FlightPlanRepository flightPlanRepo;
    @Mock private CollaboratorRepository collaboratorRepo;

    private DeactivatePilotController controller;

    private static final String PILOT_USERNAME = "pilot1";
    private static final String COMPANY_IATA   = "TP";

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        controller = new DeactivatePilotController(authz, pilotRepo, flightPlanRepo, collaboratorRepo);
    }

    // ── Authorization ────────────────────────────────────────────────────────

    @Test
    void ensureDeactivatePilotRequiresAuthorization() {
        doThrow(new IllegalStateException("Acesso Negado")).when(authz)
                .ensureAuthenticatedUserHasAnyOf(
                        AlSafeRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR,
                        AlSafeRoles.ADMIN,
                        AlSafeRoles.POWER_USER);

        assertThrows(IllegalStateException.class,
                () -> controller.deactivatePilot(PILOT_USERNAME));

        verifyNoInteractions(pilotRepo, flightPlanRepo);
    }

    // ── deactivatePilot — pilot not found ────────────────────────────────────

    @Test
    void ensureFailsWhenPilotNotFound() {
        when(pilotRepo.findByUsername(PILOT_USERNAME)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> controller.deactivatePilot(PILOT_USERNAME));

        verifyNoInteractions(flightPlanRepo);
        verify(pilotRepo, never()).save(any());
    }

    // ── deactivatePilot — business rule AC1 ──────────────────────────────────

    @Test
    void ensureFailsWhenPilotHasActiveFlightPlans() {
        final Pilot pilot = mock(Pilot.class);
        when(pilotRepo.findByUsername(PILOT_USERNAME)).thenReturn(Optional.of(pilot));
        when(flightPlanRepo.existsActiveFlightPlansForPilot(Username.valueOf(PILOT_USERNAME))).thenReturn(true);

        assertThrows(IllegalStateException.class,
                () -> controller.deactivatePilot(PILOT_USERNAME));

        verify(pilot, never()).deactivate();
        verify(pilotRepo, never()).save(any());
    }

    // ── deactivatePilot — happy path ─────────────────────────────────────────

    @Test
    void ensureDeactivatesPilotSuccessfully() {
        final Pilot pilot = mock(Pilot.class);
        when(pilotRepo.findByUsername(PILOT_USERNAME)).thenReturn(Optional.of(pilot));
        when(flightPlanRepo.existsActiveFlightPlansForPilot(Username.valueOf(PILOT_USERNAME))).thenReturn(false);
        when(pilot.systemUsername()).thenReturn(PILOT_USERNAME);
        when(pilot.companyIataCode()).thenReturn(IataCode.valueOf(COMPANY_IATA));
        when(pilot.certifiedAircraftModels()).thenReturn(Set.of(1L));
        when(pilot.isActive()).thenReturn(false);
        when(pilotRepo.save(pilot)).thenReturn(pilot);

        final PilotDTO result = controller.deactivatePilot(PILOT_USERNAME);

        verify(pilot, times(1)).deactivate();
        verify(pilotRepo, times(1)).save(pilot);
        assertNotNull(result);
        assertFalse(result.active);
    }

    @Test
    void ensureFlightCheckIsPerformedBeforeDeactivation() {
        final Pilot pilot = mock(Pilot.class);
        when(pilotRepo.findByUsername(PILOT_USERNAME)).thenReturn(Optional.of(pilot));
        when(flightPlanRepo.existsActiveFlightPlansForPilot(Username.valueOf(PILOT_USERNAME))).thenReturn(false);
        when(pilot.systemUsername()).thenReturn(PILOT_USERNAME);
        when(pilot.companyIataCode()).thenReturn(IataCode.valueOf(COMPANY_IATA));
        when(pilot.certifiedAircraftModels()).thenReturn(Set.of(1L));
        when(pilot.isActive()).thenReturn(false);
        when(pilotRepo.save(pilot)).thenReturn(pilot);

        controller.deactivatePilot(PILOT_USERNAME);

        final var inOrder = inOrder(flightPlanRepo, pilot);
        inOrder.verify(flightPlanRepo).existsActiveFlightPlansForPilot(Username.valueOf(PILOT_USERNAME));
        inOrder.verify(pilot).deactivate();
    }

    @Test
    void ensureSaveIsCalledExactlyOnce() {
        final Pilot pilot = mock(Pilot.class);
        when(pilotRepo.findByUsername(PILOT_USERNAME)).thenReturn(Optional.of(pilot));
        when(flightPlanRepo.existsActiveFlightPlansForPilot(Username.valueOf(PILOT_USERNAME))).thenReturn(false);
        when(pilot.systemUsername()).thenReturn(PILOT_USERNAME);
        when(pilot.companyIataCode()).thenReturn(IataCode.valueOf(COMPANY_IATA));
        when(pilot.certifiedAircraftModels()).thenReturn(Set.of(1L));
        when(pilot.isActive()).thenReturn(false);
        when(pilotRepo.save(pilot)).thenReturn(pilot);

        controller.deactivatePilot(PILOT_USERNAME);

        verify(pilotRepo, times(1)).save(pilot);
    }
}
