package eapli.exemplo.collaboratormanagement.application;

import eapli.exemplo.collaboratormanagement.domain.Collaborator;
import eapli.exemplo.collaboratormanagement.domain.CustomerType;
import eapli.exemplo.collaboratormanagement.repositories.CollaboratorRepository;
import eapli.exemplo.usermanagement.domain.AlSafeRoles;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.UserManagementService;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;
import eapli.framework.infrastructure.authz.domain.model.Username;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class AddCollaboratorControllerTest {

    @Mock private AuthorizationService authz;
    @Mock private UserManagementService userSvc;
    @Mock private CollaboratorRepository repo;
    @Mock private SystemUser mockSystemUser;

    private AddCollaboratorController controller;

    @Mock
    private eapli.framework.infrastructure.authz.domain.repositories.UserRepository userRepo;

    @Mock
    private eapli.exemplo.companymanagement.repositories.AirTransportCompanyRepository airTransportCompanyRepo;

    @Mock
    private eapli.exemplo.aircontrolarea.repositories.AirControlAreaRepository airControlAreaRepo;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        controller = new AddCollaboratorController(authz, userSvc, repo, userRepo, airTransportCompanyRepo, airControlAreaRepo);
    }

    @Test
    void ensureRequiresAuthorization() {
        doThrow(new IllegalStateException("Access Denied")).when(authz)
                .ensureAuthenticatedUserHasAnyOf(AlSafeRoles.BACKOFFICE_OPERATOR, AlSafeRoles.ADMIN, AlSafeRoles.POWER_USER);

        assertThrows(IllegalStateException.class, () ->
                controller.addCollaborator("user1", "Pass123!", "John", "Doe", "email@tap.pt", "910000000",
                        "TAP", CustomerType.AIR_TRANSPORT_COMPANY, "Manager", LocalDate.now().plusYears(1))
        );
        verifyNoInteractions(userSvc);
        verifyNoInteractions(repo);
    }

    @Test
    void ensureSavesCollaboratorSuccessfully() {
        when(userSvc.userOfIdentity(any())).thenReturn(Optional.empty());
        when(userSvc.allUsers()).thenReturn(List.of());
        when(repo.findAll()).thenReturn(List.of());

        when(userRepo.save(any())).thenReturn(mockSystemUser);
        when(mockSystemUser.username()).thenReturn(Username.valueOf("user1"));
        when(repo.save(any(Collaborator.class))).thenAnswer(i -> i.getArguments()[0]);

        Collaborator result = controller.addCollaborator("user1", "Pass123!", "John", "Doe", "email@tap.pt", "910000000",
                "TAP", CustomerType.AIR_TRANSPORT_COMPANY, "Manager", LocalDate.now().plusYears(1));

        assertNotNull(result);
        verify(userRepo).save(any(SystemUser.class));
        verify(repo, times(1)).save(any(Collaborator.class));
    }

    @Test
    void ensureFailsForDuplicateUsername() {
        SystemUser existingUser = mock(SystemUser.class);
        when(userSvc.userOfIdentity(Username.valueOf("duplicate"))).thenReturn(Optional.of(existingUser));

        assertThrows(IllegalArgumentException.class, () ->
                controller.addCollaborator("duplicate", "Pass123!", "John", "Doe", "email@tap.pt", "910000000",
                        "TAP", CustomerType.AIR_TRANSPORT_COMPANY, "Manager", LocalDate.now().plusYears(1))
        );
    }

    @Test
    void ensureFailsForDuplicateEmail() {
        SystemUser existingUser = mock(SystemUser.class);
        eapli.framework.general.domain.model.EmailAddress emailAddress = eapli.framework.general.domain.model.EmailAddress.valueOf("email@tap.pt");
        when(existingUser.email()).thenReturn(emailAddress);
        when(userSvc.allUsers()).thenReturn(List.of(existingUser));
        when(userSvc.userOfIdentity(any())).thenReturn(Optional.empty());
        when(repo.findAll()).thenReturn(List.of());

        assertThrows(IllegalArgumentException.class, () ->
                controller.addCollaborator("user1", "Pass123!", "John", "Doe", "email@tap.pt", "910000000",
                        "TAP", CustomerType.AIR_TRANSPORT_COMPANY, "Manager", LocalDate.now().plusYears(1))
        );
    }

    @Test
    void ensureFailsForDuplicatePhone() {
        Collaborator existingColl = mock(Collaborator.class);
        when(existingColl.systemUsername()).thenReturn("existinguser");
        when(existingColl.phoneNumber()).thenReturn("910000000");
        when(repo.findAll()).thenReturn(List.of(existingColl));
        when(userSvc.userOfIdentity(any())).thenReturn(Optional.empty());
        when(userSvc.allUsers()).thenReturn(List.of());

        assertThrows(IllegalArgumentException.class, () ->
                controller.addCollaborator("user1", "Pass123!", "John", "Doe", "email@tap.pt", "910000000",
                        "TAP", CustomerType.AIR_TRANSPORT_COMPANY, "Manager", LocalDate.now().plusYears(1))
        );
    }

    @Test
    void ensureFailsForInvalidEmailFormat() {
        when(userSvc.userOfIdentity(any())).thenReturn(Optional.empty());
        when(userSvc.allUsers()).thenReturn(List.of());
        when(repo.findAll()).thenReturn(List.of());

        assertThrows(IllegalArgumentException.class, () ->
                controller.addCollaborator("user1", "Pass123!", "John", "Doe", "invalid-email", "910000000",
                        "TAP", CustomerType.AIR_TRANSPORT_COMPANY, "Manager", LocalDate.now().plusYears(1))
        );
    }

    @Test
    void ensureFailsForInvalidPhoneFormat() {
        when(userSvc.userOfIdentity(any())).thenReturn(Optional.empty());
        when(userSvc.allUsers()).thenReturn(List.of());
        when(repo.findAll()).thenReturn(List.of());

        assertThrows(IllegalArgumentException.class, () ->
                controller.addCollaborator("user1", "Pass123!", "John", "Doe", "email@tap.pt", "invalid-phone",
                        "TAP", CustomerType.AIR_TRANSPORT_COMPANY, "Manager", LocalDate.now().plusYears(1))
        );
    }

    @Test
    void ensureFailsForPastClearanceDate() {
        when(userSvc.userOfIdentity(any())).thenReturn(Optional.empty());
        when(userSvc.allUsers()).thenReturn(List.of());
        when(repo.findAll()).thenReturn(List.of());

        assertThrows(IllegalArgumentException.class, () ->
                controller.addCollaborator("user1", "Pass123!", "John", "Doe", "email@tap.pt", "910000000",
                        "TAP", CustomerType.AIR_TRANSPORT_COMPANY, "Manager", LocalDate.now().minusDays(1))
        );
    }
}