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
import static org.mockito.Mockito.*;

public class ActivateUserControllerTest {

    @Mock
    private AuthorizationService authzService;

    @Mock
    private UserRepository userRepository;

    private ActivateUserController controller;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        controller = new ActivateUserController(authzService, userRepository);
    }

    @Test
    public void ensureAdminCanGetDeactivatedUsers() {
        ArrayList<SystemUser> users = new ArrayList<>();
        when(userRepository.findByActive(false)).thenReturn(users);

        Iterable<SystemUser> result = controller.deactivatedUsers();

        verify(authzService, times(1)).ensureAuthenticatedUserHasAnyOf(AlSafeRoles.POWER_USER, AlSafeRoles.ADMIN);
        verify(userRepository, times(1)).findByActive(false);
        assertIterableEquals(users, result);
    }

    @Test
    public void ensureAdminCanActivateUserSuccessfully() {
        SystemUser mockUser = mock(SystemUser.class);

        controller.activateUser(mockUser);

        verify(authzService, times(1)).ensureAuthenticatedUserHasAnyOf(AlSafeRoles.POWER_USER, AlSafeRoles.ADMIN);
        verify(mockUser, times(1)).activate();
        verify(userRepository, times(1)).save(mockUser);
    }
}
