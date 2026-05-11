package eapli.exemplo.collaboratormanagement.application;

import eapli.exemplo.collaboratormanagement.domain.Collaborator;
import eapli.exemplo.collaboratormanagement.domain.CustomerType;
import eapli.exemplo.collaboratormanagement.repositories.CollaboratorRepository;
import eapli.exemplo.usermanagement.domain.AlSafeRoles;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.UserManagementService;
import eapli.framework.infrastructure.authz.domain.model.Role;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;
import eapli.framework.infrastructure.authz.domain.model.Username;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(org.mockito.junit.jupiter.MockitoExtension.class)
public class AddCollaboratorControllerTest {

    @Mock
    private AuthorizationService authz;

    @Mock
    private UserManagementService userSvc;

    @Mock
    private CollaboratorRepository repo;

    // Retiramos o @InjectMocks
    private AddCollaboratorController controller;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        // Criamos o controlador manualmente usando os Mocks
        controller = new AddCollaboratorController(authz, userSvc, repo);
    }

    @Test
    public void ensureControllerOrchestratesCreationCorrectly() {
        // ... (O resto do teu teste fica exatamente igual!)
        // --- ARRANGE (Preparação do cenário) ---

        // Simular o que a framework EAPLI vai devolver ao criar o utilizador
        Set<Role> expectedRoles = new HashSet<>();
        expectedRoles.add(AlSafeRoles.CUSTOMER_COLLABORATOR);

        SystemUser mockSystemUser = mock(SystemUser.class);
        // O EAPLI usa o objeto Username para a identidade
        when(mockSystemUser.username()).thenReturn(Username.valueOf("msilva"));

        // Ensinar o Mock: "Quando o controlador pedir para registar um user com estes dados, devolve o mockSystemUser"
        when(userSvc.registerNewUser(
                eq("msilva"), eq("Password123!"), eq("Maria"), eq("Silva"), eq("maria@empresa.com"), eq(expectedRoles)
        )).thenReturn(mockSystemUser);

        // Ensinar o Mock: "Quando o controlador pedir para guardar na Base de Dados, devolve um Colaborador de sucesso"
        Collaborator mockCollaborator = mock(Collaborator.class);
        when(repo.save(any(Collaborator.class))).thenReturn(mockCollaborator);

        // --- ACT (Ação a testar) ---
        LocalDate validDate = LocalDate.now().plusYears(1);
        Collaborator result = controller.addCollaborator(
                "msilva", "Password123!", "Maria", "Silva", "maria@empresa.com",
                "TAP-123", CustomerType.AIR_TRANSPORT_COMPANY, "Gestora de Frota", validDate
        );

        // --- ASSERT (Verificações) ---
        assertNotNull(result, "O controlador deveria ter devolvido o Colaborador guardado.");

        // 1. Verificamos se o controlador validou as permissões de segurança primeiro
        verify(authz, times(1)).ensureAuthenticatedUserHasAnyOf(AlSafeRoles.BACKOFFICE_OPERATOR, AlSafeRoles.ADMIN);

        // 2. Verificamos se pediu de facto ao serviço de utilizadores para criar a conta no sistema
        verify(userSvc, times(1)).registerNewUser(
                eq("msilva"), eq("Password123!"), eq("Maria"), eq("Silva"), eq("maria@empresa.com"), eq(expectedRoles)
        );

        // 3. Verificamos se tentou guardar a nova entidade na nossa Base de Dados do Domínio
        verify(repo, times(1)).save(any(Collaborator.class));
    }
}