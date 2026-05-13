package eapli.exemplo.usermanagement.application;

import eapli.exemplo.usermanagement.domain.AlSafeRoles;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;
import eapli.framework.infrastructure.authz.domain.repositories.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.assertIterableEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class DeactivateUserControllerTest {

    @Mock
    private AuthorizationService authzService;

    @Mock
    private UserRepository userRepository;

    private DeactivateUserController controller;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        controller = new DeactivateUserController(authzService, userRepository);
    }

    @Test
    public void ensureAdminCanGetActiveUsers() {
        ArrayList<SystemUser> users = new ArrayList<>();
        when(userRepository.findByActive(true)).thenReturn(users);

        Iterable<SystemUser> result = controller.activeUsers();

        verify(authzService, times(1)).ensureAuthenticatedUserHasAnyOf(AlSafeRoles.POWER_USER, AlSafeRoles.ADMIN);
        verify(userRepository, times(1)).findByActive(true);
        assertIterableEquals(users, result);
    }

    @Test
    public void ensureAdminCanDeactivateUserSuccessfully() {
        SystemUser mockUser = mock(SystemUser.class);

        controller.deactivateUser(mockUser);

        verify(authzService, times(1)).ensureAuthenticatedUserHasAnyOf(AlSafeRoles.POWER_USER, AlSafeRoles.ADMIN);
        verify(mockUser, times(1)).deactivate(any());
        verify(userRepository, times(1)).save(mockUser);
    }
}
