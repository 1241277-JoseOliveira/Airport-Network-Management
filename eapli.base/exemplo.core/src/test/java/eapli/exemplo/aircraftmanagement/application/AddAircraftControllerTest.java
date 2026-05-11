package eapli.exemplo.aircraftmanagement.application;

import eapli.exemplo.aircraftmanagement.domain.Aircraft;
import eapli.exemplo.aircraftmanagement.domain.AircraftModel;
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

import java.util.Optional;
import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

public class AddAircraftControllerTest {

    @Mock private AuthorizationService authz;
    @Mock private AircraftRepository aircraftRepo;
    @Mock private AircraftModelRepository modelRepo;
    @Mock private AirTransportCompanyRepository companyRepo;

    private AddAircraftController controller;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        controller = new AddAircraftController(authz, aircraftRepo, modelRepo, companyRepo);
    }

    @Test
    void ensureControllerOrchestratesSuccessfully() {
        // Arrange
        AircraftModel mockModel = mock(AircraftModel.class);
        AirTransportCompany mockCompany = mock(AirTransportCompany.class);

        when(modelRepo.ofIdentity(1L)).thenReturn(Optional.of(mockModel));
        when(companyRepo.findAll()).thenReturn(Collections.singletonList(mockCompany));
        when(mockModel.isEngineCertified("Trent-700")).thenReturn(true);
        when(aircraftRepo.save(any())).thenReturn(mock(Aircraft.class));

        // Act
        Aircraft result = controller.addAircraft("CS-TQM", 1L, "TAP", "Trent-700", 10, 20, 100, "PT");

        // Assert
        assertNotNull(result);
        verify(authz).ensureAuthenticatedUserHasAnyOf(AlSafeRoles.ADMIN, AlSafeRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR);
        verify(aircraftRepo).save(any());
    }

    @Test
    void ensureThrowsExceptionWhenModelNotFound() {
        when(modelRepo.ofIdentity(99L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () ->
                controller.addAircraft("CS-TQM", 99L, "TAP", "Trent-700", 10, 20, 100, "PT")
        );
    }
}