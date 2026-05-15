package eapli.exemplo.aircraftmanagement.application;

import eapli.exemplo.aircraftmanagement.domain.Aircraft;
import eapli.exemplo.aircraftmanagement.domain.AircraftModel;
import eapli.exemplo.aircraftmanagement.repositories.AircraftModelRepository;
import eapli.exemplo.aircraftmanagement.repositories.AircraftRepository;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class RemoveEngineModelControllerTest {

    @Mock
    private AuthorizationService authz;

    @Mock
    private AircraftRepository aircraftRepo;

    @Mock
    private AircraftModelRepository modelRepo;

    @Mock
    private AircraftModel model;

    @Mock
    private Aircraft aircraft;

    private RemoveEngineModelController controller;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        controller = new RemoveEngineModelController(authz, aircraftRepo, modelRepo);
    }

    @Test
    void ensureReturnErrorIfAircraftModelDoesNotExist() {

        Long modelId = 1L;

        when(modelRepo.ofIdentity(modelId)).thenReturn(Optional.empty());

        IllegalArgumentException exception = org.junit.jupiter.api.Assertions.assertThrows(
                IllegalArgumentException.class,
                () -> controller.RemoveEngineModel("CFM56", modelId)
        );

        assertEquals("Aircraft Model not found with ID: 1", exception.getMessage());

        verify(modelRepo).ofIdentity(modelId);
    }

    @Test
    void ensureReturnErrorIfModelHasLessThanTwoCertifiedEngines() {

        Long modelId = 1L;

        Set<String> engines = new HashSet<>();
        engines.add("CFM56");

        when(modelRepo.ofIdentity(modelId)).thenReturn(Optional.of(model));
        when(model.certifiedEngines()).thenReturn(engines);

        Map.Entry<String, Boolean> result = controller.RemoveEngineModel("CFM56", modelId);

        assertFalse(result.getValue());
    }

    @Test
    void ensureReturnErrorIfEngineIsNotCertified() {

        Long modelId = 1L;

        Set<String> engines = new HashSet<>();
        engines.add("CFM56");
        engines.add("LEAP-1A");

        when(modelRepo.ofIdentity(modelId)).thenReturn(Optional.of(model));
        when(model.certifiedEngines()).thenReturn(engines);
        when(model.isEngineCertified("PW1000G")).thenReturn(false);

        Map.Entry<String, Boolean> result = controller.RemoveEngineModel("PW1000G", modelId);

        assertFalse(result.getValue());
    }

    @Test
    void ensureReturnErrorIfEngineIsBeingUsedByAircraft() {

        Long modelId = 1L;

        Set<String> engines = new HashSet<>();
        engines.add("CFM56");
        engines.add("LEAP-1A");

        List<Aircraft> aircraftList = Collections.singletonList(aircraft);

        when(modelRepo.ofIdentity(modelId)).thenReturn(Optional.of(model));
        when(model.certifiedEngines()).thenReturn(engines);
        when(model.isEngineCertified("CFM56")).thenReturn(true);

        when(aircraftRepo.findAll()).thenReturn(aircraftList);
        when(aircraft.getActiveEngine()).thenReturn("CFM56");

        Map.Entry<String, Boolean> result = controller.RemoveEngineModel("CFM56", modelId);

        assertFalse(result.getValue());
    }

    @Test
    void ensureRemoveEngineSuccessfully() {

        Long modelId = 1L;

        Set<String> engines = new HashSet<>();
        engines.add("CFM56");
        engines.add("LEAP-1A");

        List<Aircraft> aircraftList = new ArrayList<>();

        when(modelRepo.ofIdentity(modelId)).thenReturn(Optional.of(model));
        when(model.certifiedEngines()).thenReturn(engines);
        when(model.isEngineCertified("CFM56")).thenReturn(true);

        when(aircraftRepo.findAll()).thenReturn(aircraftList);

        Map.Entry<String, Boolean> result = controller.RemoveEngineModel("CFM56", modelId);

        assertTrue(result.getValue());
    }
}
