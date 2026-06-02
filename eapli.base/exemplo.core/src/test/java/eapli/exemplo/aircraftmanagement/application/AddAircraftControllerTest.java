package eapli.exemplo.aircraftmanagement.application;

import eapli.exemplo.aircraftmanagement.domain.*;
import eapli.exemplo.aircraftmanagement.repositories.AircraftModelRepository;
import eapli.exemplo.aircraftmanagement.repositories.AircraftRepository;
import eapli.exemplo.companymanagement.domain.AirTransportCompany;
import eapli.exemplo.companymanagement.repositories.AirTransportCompanyRepository;
import eapli.exemplo.usermanagement.domain.AlSafeRoles;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class AddAircraftControllerTest {

    @Mock private AuthorizationService authz;
    @Mock private AircraftRepository aircraftRepo;
    @Mock private AircraftModelRepository modelRepo;
    @Mock private AirTransportCompanyRepository companyRepo;
    @Mock private AircraftModel mockModel;
    @Mock private AirTransportCompany mockCompany;

    private AddAircraftController controller;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        controller = new AddAircraftController(authz, aircraftRepo, modelRepo, companyRepo);
    }

    @Test
    void ensureGetCertifiedEnginesForModelReturnsEngines() {
        Set<EngineModelName> engines = new HashSet<>();
        engines.add(new EngineModelName("GE90"));
        when(mockModel.certifiedEngines()).thenReturn(engines);

        Set<String> result = controller.getCertifiedEnginesForModel(mockModel);
        assertTrue(result.contains("GE90"));
    }

    @Test
    void ensureAddAircraftFailsIfEngineNotCertified() {
        when(mockModel.isEngineCertified(new EngineModelName("FakeEngine"))).thenReturn(false);
        when(aircraftRepo.containsOfIdentity(any(AircraftRegistration.class))).thenReturn(false);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                controller.addAircraft("CS-AAA", mockModel, mockCompany, "FakeEngine", 10, 20, 100, "PT",
                        OperationalStatus.ACTIVE));
        assertTrue(ex.getMessage().contains("not certified"));
        verify(aircraftRepo, never()).save(any());
    }

    @Test
    void ensureAddAircraftFailsIfDuplicateRegistration() {
        when(aircraftRepo.containsOfIdentity(any(AircraftRegistration.class))).thenReturn(true);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                controller.addAircraft("CS-AAA", mockModel, mockCompany, "GE90", 10, 20, 100, "PT",
                        OperationalStatus.ACTIVE));
        assertTrue(ex.getMessage().contains("already exists"));
        verify(aircraftRepo, never()).save(any());
    }

    @Test
    void ensureAddAircraftSucceeds() {
        when(mockModel.isEngineCertified(new EngineModelName("GE90"))).thenReturn(true);
        when(mockModel.carriesPassengers()).thenReturn(true);
        when(mockModel.maxPassengerCapacity()).thenReturn(new MaxPassengerCapacity(189));
        when(aircraftRepo.containsOfIdentity(any(AircraftRegistration.class))).thenReturn(false);
        when(aircraftRepo.save(any())).thenAnswer(i -> i.getArguments()[0]);

        Aircraft result = controller.addAircraft("CS-AAA", mockModel, mockCompany, "GE90", 10, 20, 100, "PT",
                OperationalStatus.ACTIVE);

        assertNotNull(result);
        verify(authz).ensureAuthenticatedUserHasAnyOf(AlSafeRoles.ADMIN, AlSafeRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR);
        verify(aircraftRepo, times(1)).save(any(Aircraft.class));
    }
}