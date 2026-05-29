package eapli.exemplo.usermanagement.application;

import eapli.exemplo.usermanagement.domain.AlSafeRoles;
import eapli.framework.general.domain.model.EmailAddress;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.UserManagementService;
import eapli.framework.infrastructure.authz.domain.model.Role;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;
import eapli.framework.infrastructure.authz.domain.model.Username;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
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

        // Mocking validation methods as not exists yet
        when(userManagementService.userOfIdentity(any())).thenReturn(Optional.empty());
        when(userManagementService.allUsers()).thenReturn(List.of());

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

    @Test
    public void ensureFailsForDuplicateUsername() {
        // Arrange
        Set<Role> roles = new HashSet<>();
        roles.add(AlSafeRoles.BACKOFFICE_OPERATOR);
        SystemUser existingUser = mock(SystemUser.class);
        
        when(userManagementService.userOfIdentity(Username.valueOf("duplicate"))).thenReturn(Optional.of(existingUser));

        // Act & Assert
        assertThrows(IllegalArgumentException.class,
                () -> controller.addUser("duplicate", "Password123!", "Jose", "Silva", "jose@alsafe.com", roles));
    }

    @Test
    public void ensureFailsForDuplicateEmail() {
        // Arrange
        Set<Role> roles = new HashSet<>();
        roles.add(AlSafeRoles.BACKOFFICE_OPERATOR);
        SystemUser existingUser = mock(SystemUser.class);
        
        EmailAddress emailAddress = EmailAddress.valueOf("jose@alsafe.com");
        when(existingUser.email()).thenReturn(emailAddress);
        when(userManagementService.allUsers()).thenReturn(List.of(existingUser));
        when(userManagementService.userOfIdentity(any())).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(IllegalArgumentException.class,
                () -> controller.addUser("newuser", "Password123!", "Jose", "Silva", "jose@alsafe.com", roles));
    }

    @Test
    public void ensureFailsForInvalidEmailFormat() {
        // Arrange
        Set<Role> roles = new HashSet<>();
        roles.add(AlSafeRoles.BACKOFFICE_OPERATOR);

        // Act & Assert
        assertThrows(IllegalArgumentException.class,
                () -> controller.addUser("newuser", "Password123!", "Jose", "Silva", "invalid-email", roles));
        assertThrows(IllegalArgumentException.class,
                () -> controller.addUser("newuser", "Password123!", "Jose", "Silva", "invalid@", roles));
        assertThrows(IllegalArgumentException.class,
                () -> controller.addUser("newuser", "Password123!", "Jose", "Silva", "   ", roles));
    }

    @Test
    public void ensureIsValidEmailWorksCorrectly() {
        // Act & Assert
        assertTrue(controller.isValidEmail("test@example.com"));
        assertTrue(controller.isValidEmail("user.name+tag+sorting@example.com"));
        assertFalse(controller.isValidEmail("test@example"));
        assertFalse(controller.isValidEmail("testexample.com"));
        assertFalse(controller.isValidEmail("   "));
        assertFalse(controller.isValidEmail(null));
    }

    @Test
    public void ensureIsUsernameExistsWorksCorrectly() {
        // Arrange
        SystemUser existingUser = mock(SystemUser.class);
        when(userManagementService.userOfIdentity(Username.valueOf("existing"))).thenReturn(Optional.of(existingUser));
        when(userManagementService.userOfIdentity(Username.valueOf("notexisting"))).thenReturn(Optional.empty());

        // Act & Assert
        assertTrue(controller.isUsernameExists("existing"));
        assertFalse(controller.isUsernameExists("notexisting"));
    }

    @Test
    public void ensureIsEmailExistsWorksCorrectly() {
        // Arrange
        SystemUser existingUser = mock(SystemUser.class);
        EmailAddress emailAddress = EmailAddress.valueOf("existing@alsafe.com");
        when(existingUser.email()).thenReturn(emailAddress);
        when(userManagementService.allUsers()).thenReturn(List.of(existingUser));

        // Act & Assert
        assertTrue(controller.isEmailExists("existing@alsafe.com"));
        assertFalse(controller.isEmailExists("notexisting@alsafe.com"));
    }
}