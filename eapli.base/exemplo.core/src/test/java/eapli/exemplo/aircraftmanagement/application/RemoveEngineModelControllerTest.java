package eapli.exemplo.aircraftmanagement.application;

import eapli.exemplo.aircraftmanagement.domain.*;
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

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> controller.RemoveEngineModel("CFM56", modelId)
        );

        assertEquals("Aircraft Model not found with ID: 1", exception.getMessage());
        verify(modelRepo).ofIdentity(modelId);
    }

    @Test
    void ensureReturnErrorIfModelHasLessThanTwoCertifiedEngines() {
        Long modelId = 1L;

        Set<EngineModelName> engines = new HashSet<>();
        engines.add(new EngineModelName("CFM56"));

        when(modelRepo.ofIdentity(modelId)).thenReturn(Optional.of(model));
        when(model.certifiedEngines()).thenReturn(engines);

        Map.Entry<String, Boolean> result = controller.RemoveEngineModel("CFM56", modelId);

        assertFalse(result.getValue());
    }

    @Test
    void ensureReturnErrorIfEngineIsNotCertified() {
        Long modelId = 1L;

        Set<EngineModelName> engines = new HashSet<>();
        engines.add(new EngineModelName("CFM56"));
        engines.add(new EngineModelName("LEAP-1A"));

        when(modelRepo.ofIdentity(modelId)).thenReturn(Optional.of(model));
        when(model.certifiedEngines()).thenReturn(engines);
        when(model.isEngineCertified(new EngineModelName("PW1000G"))).thenReturn(false);

        Map.Entry<String, Boolean> result = controller.RemoveEngineModel("PW1000G", modelId);

        assertFalse(result.getValue());
    }

    @Test
    void ensureReturnErrorIfEngineIsBeingUsedByAircraft() {
        Long modelId = 1L;

        Set<EngineModelName> engines = new HashSet<>();
        engines.add(new EngineModelName("CFM56"));
        engines.add(new EngineModelName("LEAP-1A"));

        List<Aircraft> aircraftList = Collections.singletonList(aircraft);

        when(modelRepo.ofIdentity(modelId)).thenReturn(Optional.of(model));
        when(model.certifiedEngines()).thenReturn(engines);
        when(model.isEngineCertified(new EngineModelName("CFM56"))).thenReturn(true);

        when(aircraftRepo.findAll()).thenReturn(aircraftList);
        when(aircraft.getActiveEngine()).thenReturn(new EngineModelName("CFM56"));

        Map.Entry<String, Boolean> result = controller.RemoveEngineModel("CFM56", modelId);

        assertFalse(result.getValue());
    }

    @Test
    void ensureRemoveEngineSuccessfully() {
        Long modelId = 1L;

        Set<EngineModelName> engines = new HashSet<>();
        engines.add(new EngineModelName("CFM56"));
        engines.add(new EngineModelName("LEAP-1A"));

        List<Aircraft> aircraftList = new ArrayList<>();

        when(modelRepo.ofIdentity(modelId)).thenReturn(Optional.of(model));
        when(model.certifiedEngines()).thenReturn(engines);
        when(model.isEngineCertified(new EngineModelName("CFM56"))).thenReturn(true);

        when(aircraftRepo.findAll()).thenReturn(aircraftList);
        when(modelRepo.save(any(AircraftModel.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Map.Entry<String, Boolean> result = controller.RemoveEngineModel("CFM56", modelId);

        assertTrue(result.getValue());
        verify(model).decertifyEngine(new EngineModelName("CFM56"));
        verify(modelRepo).save(model);
    }
}
