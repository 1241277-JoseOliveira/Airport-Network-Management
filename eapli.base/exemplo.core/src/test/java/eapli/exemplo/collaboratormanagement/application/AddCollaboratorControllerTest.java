package eapli.exemplo.collaboratormanagement.application;

import eapli.exemplo.collaboratormanagement.domain.Collaborator;
import eapli.exemplo.collaboratormanagement.domain.CustomerType;
import eapli.exemplo.collaboratormanagement.repositories.CollaboratorRepository;
import eapli.exemplo.usermanagement.domain.AlSafeRoles;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.UserManagementService;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class AddCollaboratorControllerTest {

    @Mock private AuthorizationService authz;
    @Mock private UserManagementService userSvc;
    @Mock private CollaboratorRepository repo;
    @Mock private SystemUser mockSystemUser;

    private AddCollaboratorController controller;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        controller = new AddCollaboratorController(authz, userSvc, repo);
    }

    @Test
    void ensureRequiresAuthorization() {
        doThrow(new IllegalStateException("Acesso Negado")).when(authz)
                .ensureAuthenticatedUserHasAnyOf(AlSafeRoles.BACKOFFICE_OPERATOR, AlSafeRoles.ADMIN, AlSafeRoles.POWER_USER);

        assertThrows(IllegalStateException.class, () ->
                controller.addCollaborator("user1", "Pass123!", "John", "Doe", "email@tap.pt", "910000000",
                        "TAP", CustomerType.AIR_TRANSPORT_COMPANY, "Manager", LocalDate.now())
        );
        verifyNoInteractions(userSvc);
        verifyNoInteractions(repo);
    }

    @Test
    void ensureSavesCollaboratorSuccessfully() {
        when(userSvc.registerNewUser(anyString(), anyString(), anyString(), anyString(), anyString(), anySet()))
                .thenReturn(mockSystemUser);
        when(mockSystemUser.username()).thenReturn(eapli.framework.infrastructure.authz.domain.model.Username.valueOf("user1"));
        when(repo.save(any(Collaborator.class))).thenAnswer(i -> i.getArguments()[0]);

        Collaborator result = controller.addCollaborator("user1", "Pass123!", "John", "Doe", "email@tap.pt", "910000000",
                "TAP", CustomerType.AIR_TRANSPORT_COMPANY, "Manager", LocalDate.now());

        assertNotNull(result);
        verify(userSvc, times(1)).registerNewUser(eq("user1"), eq("Pass123!"), eq("John"), eq("Doe"), eq("email@tap.pt"), anySet());
        verify(repo, times(1)).save(any(Collaborator.class));
    }
}