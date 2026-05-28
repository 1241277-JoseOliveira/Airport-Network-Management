package eapli.exemplo.pilotmanagement.application;

import eapli.exemplo.aircraftmanagement.domain.AircraftModel;
import eapli.exemplo.aircraftmanagement.repositories.AircraftModelRepository;
import eapli.exemplo.collaboratormanagement.domain.Collaborator;
import eapli.exemplo.collaboratormanagement.repositories.CollaboratorRepository;
import eapli.exemplo.pilotmanagement.domain.Pilot;
import eapli.exemplo.pilotmanagement.repositories.PilotRepository;
import eapli.exemplo.usermanagement.domain.AlSafeRoles;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.UserManagementService;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class AddPilotControllerTest {

    @Mock private AuthorizationService authz;
    @Mock private UserManagementService userSvc;
    @Mock private CollaboratorRepository collaboratorRepo;
    @Mock private PilotRepository pilotRepo;
    @Mock private AircraftModelRepository aircraftModelRepo;
    @Mock private AircraftModel mockAircraftModel;
    @Mock private SystemUser mockSystemUser;

    private AddPilotController controller;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        controller = new AddPilotController(authz, userSvc, collaboratorRepo, pilotRepo, aircraftModelRepo);
    }

    @Test
    void ensureRequiresAuthorization() {
        doThrow(new IllegalStateException("Acesso Negado")).when(authz)
                .ensureAuthenticatedUserHasAnyOf(AlSafeRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR, AlSafeRoles.ADMIN, AlSafeRoles.POWER_USER);

        final Set<Long> models = new HashSet<>();
        models.add(1L);

        assertThrows(IllegalStateException.class, () ->
                controller.addPilot("pilot1", "Pass123!", "John", "Doe", "pilot1@alsafe.com", "912345678", "TP", models)
        );
        verifyNoInteractions(userSvc, pilotRepo);
    }

    @Test
    void ensureFailsForMissingCertifiedModels() {
        assertThrows(IllegalArgumentException.class, () ->
                controller.addPilot("pilot1", "Pass123!", "John", "Doe", "pilot1@alsafe.com", "912345678", "TP", null)
        );
        assertThrows(IllegalArgumentException.class, () ->
                controller.addPilot("pilot1", "Pass123!", "John", "Doe", "pilot1@alsafe.com", "912345678", "TP", new HashSet<>())
        );
    }

    @Test
    void ensureFailsForNonExistingAircraftModel() {
        when(aircraftModelRepo.ofIdentity(99L)).thenReturn(Optional.empty());

        final Set<Long> models = new HashSet<>();
        models.add(99L);

        assertThrows(IllegalArgumentException.class, () ->
                controller.addPilot("pilot1", "Pass123!", "John", "Doe", "pilot1@alsafe.com", "912345678", "TP", models)
        );
    }

    @Test
    void ensureSavesPilotSuccessfully() {
        final Set<Long> models = new HashSet<>();
        models.add(1L);

        when(aircraftModelRepo.ofIdentity(1L)).thenReturn(Optional.of(mockAircraftModel));
        when(userSvc.userOfIdentity(any())).thenReturn(Optional.empty());
        when(userSvc.registerNewUser(anyString(), anyString(), anyString(), anyString(), anyString(), anySet()))
                .thenReturn(mockSystemUser);
        when(mockSystemUser.username()).thenReturn(eapli.framework.infrastructure.authz.domain.model.Username.valueOf("pilot1"));
        when(collaboratorRepo.findAll()).thenReturn(Collections.emptyList());
        when(pilotRepo.save(any(Pilot.class))).thenAnswer(i -> i.getArguments()[0]);

        final Pilot result = controller.addPilot("pilot1", "Pass123!", "John", "Doe", "pilot1@alsafe.com", "912345678", "TP", models);

        assertNotNull(result);
        verify(pilotRepo, times(1)).save(any(Pilot.class));
        verify(userSvc, times(1)).registerNewUser(eq("pilot1"), eq("Pass123!"), eq("John"), eq("Doe"), eq("pilot1@alsafe.com"), anySet());
        verify(collaboratorRepo, times(1)).save(any(Collaborator.class));
    }

    @Test
    void ensureFailsForDuplicateUsernamePilotRepo() {
        final Set<Long> models = new HashSet<>();
        models.add(1L);
        when(pilotRepo.findByUsername("pilot1")).thenReturn(Optional.of(mock(Pilot.class)));

        assertThrows(IllegalArgumentException.class, () ->
                controller.addPilot("pilot1", "Pass123!", "John", "Doe", "pilot1@alsafe.com", "912345678", "TP", models)
        );
    }

    @Test
    void ensureFailsForDuplicateUsernameUserSvc() {
        final Set<Long> models = new HashSet<>();
        models.add(1L);
        when(pilotRepo.findByUsername("pilot1")).thenReturn(Optional.empty());
        when(userSvc.userOfIdentity(any())).thenReturn(Optional.of(mockSystemUser));

        assertThrows(IllegalArgumentException.class, () ->
                controller.addPilot("pilot1", "Pass123!", "John", "Doe", "pilot1@alsafe.com", "912345678", "TP", models)
        );
    }

    @Test
    void ensureFailsForDuplicateUsernameCollaboratorRepo() {
        final Set<Long> models = new HashSet<>();
        models.add(1L);
        when(pilotRepo.findByUsername("pilot1")).thenReturn(Optional.empty());
        when(userSvc.userOfIdentity(any())).thenReturn(Optional.empty());

        final Collaborator mockCol = mock(Collaborator.class);
        when(mockCol.systemUsername()).thenReturn("pilot1");
        when(collaboratorRepo.findAll()).thenReturn(List.of(mockCol));

        assertThrows(IllegalArgumentException.class, () ->
                controller.addPilot("pilot1", "Pass123!", "John", "Doe", "pilot1@alsafe.com", "912345678", "TP", models)
        );
    }

    @Test
    void ensureFailsForDuplicateEmailUserSvc() {
        final Set<Long> models = new HashSet<>();
        models.add(1L);
        when(pilotRepo.findByUsername("pilot1")).thenReturn(Optional.empty());
        when(userSvc.userOfIdentity(any())).thenReturn(Optional.empty());
        when(collaboratorRepo.findAll()).thenReturn(Collections.emptyList());

        final SystemUser otherUser = mock(SystemUser.class);
        when(otherUser.email()).thenReturn(eapli.framework.general.domain.model.EmailAddress.valueOf("pilot1@alsafe.com"));
        when(userSvc.allUsers()).thenReturn(List.of(otherUser));

        assertThrows(IllegalArgumentException.class, () ->
                controller.addPilot("pilot1", "Pass123!", "John", "Doe", "pilot1@alsafe.com", "912345678", "TP", models)
        );
    }

    @Test
    void ensureFailsForDuplicateEmailCollaboratorRepo() {
        final Set<Long> models = new HashSet<>();
        models.add(1L);
        when(pilotRepo.findByUsername("pilot1")).thenReturn(Optional.empty());
        when(userSvc.userOfIdentity(any())).thenReturn(Optional.empty());
        when(userSvc.allUsers()).thenReturn(Collections.emptyList());

        final Collaborator mockCol = mock(Collaborator.class);
        when(mockCol.systemUsername()).thenReturn("otherPilot");
        when(mockCol.email()).thenReturn("pilot1@alsafe.com");
        when(collaboratorRepo.findAll()).thenReturn(List.of(mockCol));

        assertThrows(IllegalArgumentException.class, () ->
                controller.addPilot("pilot1", "Pass123!", "John", "Doe", "pilot1@alsafe.com", "912345678", "TP", models)
        );
    }

    @Test
    void ensureFailsForDuplicatePhoneCollaboratorRepo() {
        final Set<Long> models = new HashSet<>();
        models.add(1L);
        when(pilotRepo.findByUsername("pilot1")).thenReturn(Optional.empty());
        when(userSvc.userOfIdentity(any())).thenReturn(Optional.empty());
        when(userSvc.allUsers()).thenReturn(Collections.emptyList());

        final Collaborator mockCol = mock(Collaborator.class);
        when(mockCol.systemUsername()).thenReturn("otherPilot");
        when(mockCol.email()).thenReturn("other@alsafe.com");
        when(mockCol.phoneNumber()).thenReturn("912345678");
        when(collaboratorRepo.findAll()).thenReturn(List.of(mockCol));

        assertThrows(IllegalArgumentException.class, () ->
                controller.addPilot("pilot1", "Pass123!", "John", "Doe", "pilot1@alsafe.com", "912345678", "TP", models)
        );
    }

    @Test
    void ensureValidEmailFormatAccepted() {
        assertTrue(controller.isValidEmail("pilot@alsafe.com"));
        assertTrue(controller.isValidEmail("a@b.pt"));
        assertFalse(controller.isValidEmail("pilot"));
        assertFalse(controller.isValidEmail("pilot@"));
        assertFalse(controller.isValidEmail("pilot@alsafe"));
        assertFalse(controller.isValidEmail(null));
        assertFalse(controller.isValidEmail("   "));
    }

    @Test
    void ensureValidPhoneFormatAccepted() {
        assertTrue(controller.isValidPhone("912345678"));
        assertTrue(controller.isValidPhone("+351912345678"));
        assertFalse(controller.isValidPhone("9123")); 
        assertFalse(controller.isValidPhone("abc123456")); 
        assertFalse(controller.isValidPhone(null));
        assertFalse(controller.isValidPhone("   "));
    }

    @Test
    void ensureFailsForInvalidEmailFormat() {
        final Set<Long> models = new HashSet<>();
        models.add(1L);

        assertThrows(IllegalArgumentException.class, () ->
                controller.addPilot("pilot1", "Pass123!", "John", "Doe", "invalid-email", "912345678", "TP", models)
        );
    }

    @Test
    void ensureFailsForInvalidPhoneFormat() {
        final Set<Long> models = new HashSet<>();
        models.add(1L);

        assertThrows(IllegalArgumentException.class, () ->
                controller.addPilot("pilot1", "Pass123!", "John", "Doe", "pilot1@alsafe.com", "invalid-phone", "TP", models)
        );
    }
}
