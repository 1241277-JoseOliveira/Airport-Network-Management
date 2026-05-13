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

import java.util.Collections;
import java.util.HashSet;
import java.util.Optional;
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
    void ensureGetCertifiedEnginesForModelThrowsIfModelNotFound() {
        when(modelRepo.ofIdentity(99L)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> controller.getCertifiedEnginesForModel(99L));
    }

    @Test
    void ensureGetCertifiedEnginesForModelReturnsEngines() {
        Set<String> engines = new HashSet<>();
        engines.add("GE90");
        when(modelRepo.ofIdentity(1L)).thenReturn(Optional.of(mockModel));
        when(mockModel.certifiedEngines()).thenReturn(engines);

        Set<String> result = controller.getCertifiedEnginesForModel(1L);
        assertTrue(result.contains("GE90"));
    }

    @Test
    void ensureAddAircraftFailsIfModelNotFound() {
        when(modelRepo.ofIdentity(99L)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () ->
                controller.addAircraft("CS-AAA", 99L, "TAP", "GE90", 10, 20, 100, "PT"));
        verifyNoInteractions(aircraftRepo);
    }

    @Test
    void ensureAddAircraftFailsIfEngineNotCertified() {
        when(modelRepo.ofIdentity(1L)).thenReturn(Optional.of(mockModel));
        when(mockModel.isEngineCertified("FakeEngine")).thenReturn(false);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                controller.addAircraft("CS-AAA", 1L, "TAP", "FakeEngine", 10, 20, 100, "PT"));
        assertTrue(ex.getMessage().contains("not certified"));
        verifyNoInteractions(aircraftRepo);
    }

    @Test
    void ensureAddAircraftFailsIfNoCompanyInDatabase() {
        when(modelRepo.ofIdentity(1L)).thenReturn(Optional.of(mockModel));
        when(mockModel.isEngineCertified("GE90")).thenReturn(true);
        when(companyRepo.findAll()).thenReturn(Collections.emptyList());

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                controller.addAircraft("CS-AAA", 1L, "TAP", "GE90", 10, 20, 100, "PT"));
        assertTrue(ex.getMessage().contains("No Air Transport Company found"));
        verifyNoInteractions(aircraftRepo);
    }

    @Test
    void ensureAddAircraftSucceeds() {
        when(modelRepo.ofIdentity(1L)).thenReturn(Optional.of(mockModel));
        when(mockModel.isEngineCertified("GE90")).thenReturn(true);
        when(companyRepo.findAll()).thenReturn(Collections.singletonList(mockCompany));
        when(aircraftRepo.save(any())).thenAnswer(i -> i.getArguments()[0]);

        Aircraft result = controller.addAircraft("CS-AAA", 1L, "TAP", "GE90", 10, 20, 100, "PT");

        assertNotNull(result);
        verify(authz).ensureAuthenticatedUserHasAnyOf(AlSafeRoles.ADMIN, AlSafeRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR);
        verify(aircraftRepo, times(1)).save(any(Aircraft.class));
    }
}