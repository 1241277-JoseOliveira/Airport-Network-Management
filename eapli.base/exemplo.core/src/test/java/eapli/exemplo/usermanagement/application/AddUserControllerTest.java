package eapli.exemplo.usermanagement.application;

import eapli.exemplo.usermanagement.domain.AlSafeRoles;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.UserManagementService;
import eapli.framework.infrastructure.authz.domain.model.Role;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

public class AddUserControllerTest {

    @Mock
    private AuthorizationService authzService;

    @Mock
    private UserManagementService userManagementService;

    // Criamos a variável sem o @InjectMocks problemático
    private AddUserController controller;

    @BeforeEach
    public void setUp() {
        // Inicia o Mockito
        MockitoAnnotations.openMocks(this);
        // Usamos o construtor extra que acabámos de criar no Passo 2!
        controller = new AddUserController(authzService, userManagementService);
    }

    @Test
    public void ensureAdminCanAddUserSuccessfully() {
        // --- ARRANGE ---
        Set<Role> roles = new HashSet<>();
        roles.add(AlSafeRoles.BACKOFFICE_OPERATOR);

        SystemUser mockUser = mock(SystemUser.class);

        // Quando o controlador chamar a framework, nós devolvemos o boneco falso
        when(userManagementService.registerNewUser(
                eq("josesilva"), eq("Password1"), eq("Jose"), eq("Silva"), eq("jose@alsafe.com"), eq(roles)
        )).thenReturn(mockUser);

        // --- ACT ---
        SystemUser result = controller.addUser("josesilva", "Password1", "Jose", "Silva", "jose@alsafe.com", roles);

        // --- ASSERT ---
        assertNotNull(result, "O utilizador não devia ser nulo");

        // Verifica se a segurança da framework foi chamada antes de criar o user
        verify(authzService, times(1)).ensureAuthenticatedUserHasAnyOf(AlSafeRoles.POWER_USER, AlSafeRoles.ADMIN);
    }

    @Test
    public void ensureAuthorizationFailurePreventsUserCreation() {
        // Arrange
        doThrow(new RuntimeException("Unauthorized"))
                .when(authzService).ensureAuthenticatedUserHasAnyOf(AlSafeRoles.POWER_USER, AlSafeRoles.ADMIN);

        Set<Role> roles = new HashSet<>();
        roles.add(AlSafeRoles.BACKOFFICE_OPERATOR);

        // Act & Assert
        assertThrows(RuntimeException.class,
                () -> controller.addUser("josesilva", "Password1", "Jose", "Silva", "jose@alsafe.com", roles));

        // Verify the service was never called
        verify(userManagementService, never()).registerNewUser(
                anyString(), anyString(), anyString(), anyString(), anyString(), anySet());
    }
}