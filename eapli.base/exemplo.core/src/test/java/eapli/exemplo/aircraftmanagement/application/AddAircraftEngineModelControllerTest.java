package eapli.exemplo.aircraftmanagement.application;

import eapli.exemplo.aircraftmanagement.domain.*;
import eapli.exemplo.aircraftmanagement.repositories.AircraftEngineModelRepository;
import eapli.exemplo.usermanagement.domain.AlSafeRoles;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.domain.model.Role;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AddAircraftEngineModelControllerTest {

    private static class AuthorizationServiceStub extends AuthorizationService {
        private boolean shouldFail = false;
        private boolean wasCalled = false;

        public void setFail(boolean shouldFail) {
            this.shouldFail = shouldFail;
        }

        public boolean wasCalled() {
            return wasCalled;
        }

        @Override
        public void ensureAuthenticatedUserHasAnyOf(Role... roles) {
            wasCalled = true;
            if (shouldFail) {
                throw new RuntimeException("Unauthorized");
            }
        }
    }

    private AuthorizationServiceStub authz;

    @Mock
    private AircraftEngineModelRepository repository;

    private AddAircraftEngineModelController controller;

    @BeforeEach
    void setUp() {
        authz = new AuthorizationServiceStub();
        controller = new AddAircraftEngineModelController(authz, repository);
    }

    @Test
    void ensureMustBeAuthorizedToAddEngineModel() {
        authz.setFail(true);

        assertThrows(RuntimeException.class,
                () -> controller.addAircraftEngineModel("CFM LEAP-1B", "CFM International",
                        EngineType.TURBOFAN, 130.0, EngineFuelType.JET_A1, 0.5));
        verifyNoInteractions(repository);
    }

    @Test
    void ensureValidEngineModelIsRegistered() {
        when(repository.findByNameAndManufacturer("CFM LEAP-1B", "CFM International"))
                .thenReturn(new ArrayList<>());
        when(repository.save(any(AircraftEngineModel.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        AircraftEngineModel result = controller.addAircraftEngineModel(
                "CFM LEAP-1B", "CFM International",
                EngineType.TURBOFAN, 130.0, EngineFuelType.JET_A1, 0.5);

        assertTrue(authz.wasCalled());
        assertNotNull(result);
        assertEquals(new EngineModelName("CFM LEAP-1B"), result.modelName());
        assertEquals(new Manufacturer("CFM International"), result.manufacturer());
        assertEquals(EngineType.TURBOFAN, result.type());
        assertEquals(new Power(130.0), result.power());
        assertEquals(EngineFuelType.JET_A1, result.fuelType());
        assertEquals(new Efficiency(0.5), result.efficiency());
        verify(repository, times(1)).save(any(AircraftEngineModel.class));
    }

    @Test
    void ensureDuplicateNameAndManufacturerIsRejected() {
        AircraftEngineModel existing = new AircraftEngineModel(
                new EngineModelName("CFM LEAP-1B"), new Manufacturer("CFM International"),
                EngineType.TURBOFAN, new Power(130.0), EngineFuelType.JET_A1, new Efficiency(0.5));
        List<AircraftEngineModel> duplicates = new ArrayList<>();
        duplicates.add(existing);
        when(repository.findByNameAndManufacturer("CFM LEAP-1B", "CFM International"))
                .thenReturn(duplicates);

        assertThrows(IllegalArgumentException.class,
                () -> controller.addAircraftEngineModel("CFM LEAP-1B", "CFM International",
                        EngineType.TURBOFAN, 130.0, EngineFuelType.JET_A1, 0.5));
        verify(repository, never()).save(any());
    }

    @Test
    void ensureInvalidDataIsRejected() {
        when(repository.findByNameAndManufacturer(anyString(), anyString()))
                .thenReturn(new ArrayList<>());

        assertThrows(IllegalArgumentException.class,
                () -> controller.addAircraftEngineModel("", "CFM International",
                        EngineType.TURBOFAN, 130.0, EngineFuelType.JET_A1, 0.5));
        verify(repository, never()).save(any());
    }
}
