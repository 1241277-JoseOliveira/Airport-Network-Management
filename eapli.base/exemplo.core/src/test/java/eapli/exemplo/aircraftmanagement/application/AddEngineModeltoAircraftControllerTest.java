package eapli.exemplo.aircraftmanagement.application;

import eapli.exemplo.aircraftmanagement.domain.*;
import eapli.exemplo.aircraftmanagement.repositories.AircraftEngineModelRepository;
import eapli.exemplo.aircraftmanagement.repositories.AircraftModelRepository;
import eapli.exemplo.usermanagement.domain.ExemploRoles;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AddEngineModeltoAircraftControllerTest {

    @Mock
    private AuthorizationService authz;
    @Mock
    private AircraftModelRepository aircraftModelRepository;
    @Mock
    private AircraftEngineModelRepository engineModelRepository;
    @Mock
    private AircraftEngineModel engineModel;

    private AddEngineModeltoAircraftController controller;
    private AircraftModel aircraftModel;

    @BeforeEach
    void setUp() {
        controller = new AddEngineModeltoAircraftController(authz, aircraftModelRepository, engineModelRepository);

        final Set<EngineModelName> certifiedEngines = new HashSet<>();
        certifiedEngines.add(new EngineModelName("GE90"));
        aircraftModel = new AircraftModel(
                new AircraftModelName("737 MAX 8"),
                new Manufacturer("Boeing"),
                AircraftType.PASSENGER,
                EngineType.TURBOFAN,
                new EmptyWeight(41000.0),
                new MaxTakeOffWeight(82000.0),
                new MaxFuelCapacity(25000.0),
                new ServiceCeiling(12000.0),
                new CruiseSpeed(850.0),
                new WingArea(127.0),
                new DragCoefficient(0.02),
                new LiftCoefficient(0.5),
                certifiedEngines,
                new MaxPassengerCapacity(189)
        );
    }

    @Test
    void ensureAircraftModelsRequiresAuthorization() {
        when(aircraftModelRepository.findAll()).thenReturn(Collections.singletonList(aircraftModel));

        controller.aircraftModels();

        verify(authz).ensureAuthenticatedUserHasAnyOf(ExemploRoles.BACKOFFICE_OPERATOR, ExemploRoles.ADMIN);
        verify(aircraftModelRepository).findAll();
    }

    @Test
    void ensureEngineModelsRequiresAuthorization() {
        when(engineModelRepository.findAll()).thenReturn(Collections.emptyList());

        controller.engineModels();

        verify(authz).ensureAuthenticatedUserHasAnyOf(ExemploRoles.BACKOFFICE_OPERATOR, ExemploRoles.ADMIN);
        verify(engineModelRepository).findAll();
    }

    @Test
    void ensureAddEngineFailsIfAircraftModelIdIsEmpty() {
        assertThrows(IllegalArgumentException.class,
                () -> controller.addEngineModelToAircraft("  ", "2"));
        verifyNoInteractions(aircraftModelRepository, engineModelRepository);
    }

    @Test
    void ensureAddEngineFailsIfEngineModelIdIsEmpty() {
        assertThrows(IllegalArgumentException.class,
                () -> controller.addEngineModelToAircraft("1", ""));
        verifyNoInteractions(aircraftModelRepository, engineModelRepository);
    }

    @Test
    void ensureAddEngineFailsIfAircraftModelIdIsNotNumeric() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> controller.addEngineModelToAircraft("abc", "2"));
        assertTrue(ex.getMessage().contains("numeric"));
        verifyNoInteractions(aircraftModelRepository, engineModelRepository);
    }

    @Test
    void ensureAddEngineFailsIfEngineModelIdIsNotNumeric() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> controller.addEngineModelToAircraft("1", "xyz"));
        assertTrue(ex.getMessage().contains("numeric"));
        verifyNoInteractions(aircraftModelRepository, engineModelRepository);
    }

    @Test
    void ensureAddEngineFailsIfAircraftModelNotFound() {
        when(aircraftModelRepository.ofIdentity(99L)).thenReturn(Optional.empty());

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> controller.addEngineModelToAircraft("99", "2"));
        assertTrue(ex.getMessage().contains("Aircraft Model not found"));
        verify(engineModelRepository, never()).ofIdentity(any());
        verify(aircraftModelRepository, never()).save(any());
    }

    @Test
    void ensureAddEngineFailsIfEngineModelNotFound() {
        when(aircraftModelRepository.ofIdentity(1L)).thenReturn(Optional.of(aircraftModel));
        when(engineModelRepository.ofIdentity(99L)).thenReturn(Optional.empty());

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> controller.addEngineModelToAircraft("1", "99"));
        assertTrue(ex.getMessage().contains("Engine Model not found"));
        verify(aircraftModelRepository, never()).save(any());
    }

    @Test
    void ensureAddEngineFailsIfEngineAlreadyCertified() {
        when(aircraftModelRepository.ofIdentity(1L)).thenReturn(Optional.of(aircraftModel));
        when(engineModelRepository.ofIdentity(2L)).thenReturn(Optional.of(engineModel));
        when(engineModel.modelName()).thenReturn(new EngineModelName("GE90"));
        when(engineModel.type()).thenReturn(EngineType.TURBOFAN);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> controller.addEngineModelToAircraft("1", "2"));
        assertTrue(ex.getMessage().contains("já está certificado"));
        verify(aircraftModelRepository, never()).save(any());
    }

    @Test
    void ensureAddEngineModelToAircraftSucceeds() {
        when(aircraftModelRepository.ofIdentity(1L)).thenReturn(Optional.of(aircraftModel));
        when(engineModelRepository.ofIdentity(2L)).thenReturn(Optional.of(engineModel));
        when(engineModel.modelName()).thenReturn(new EngineModelName("CFM LEAP-1B"));
        when(engineModel.type()).thenReturn(EngineType.TURBOFAN);
        when(aircraftModelRepository.save(any(AircraftModel.class))).thenAnswer(invocation -> invocation.getArgument(0));

        final AircraftModel result = controller.addEngineModelToAircraft("1", "2");

        verify(authz).ensureAuthenticatedUserHasAnyOf(ExemploRoles.BACKOFFICE_OPERATOR, ExemploRoles.ADMIN);
        verify(aircraftModelRepository, times(1)).save(aircraftModel);
        assertTrue(result.certifiedEngines().contains(new EngineModelName("GE90")));
        assertTrue(result.certifiedEngines().contains(new EngineModelName("CFM LEAP-1B")));
    }
}
