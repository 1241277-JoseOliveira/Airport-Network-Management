package eapli.exemplo.usermanagement.application;

import eapli.exemplo.usermanagement.domain.AlSafeRoles;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.exceptions.UnauthorizedException;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;
import eapli.framework.infrastructure.authz.domain.repositories.UserRepository;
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
class ActivateUserControllerTest {

    @Mock
    private AuthorizationService authz;

    @Mock
    private UserRepository userRepository;

    @Mock
    private SystemUser user;

    private ActivateUserController controller;

    @BeforeEach
    void setUp() {
        controller = new ActivateUserController(authz, userRepository);
    }

    @Test
    void ensureAdminCanGetDeactivatedUsers() {
        final List<SystemUser> users = List.of(user);
        when(userRepository.findByActive(false)).thenReturn(users);

        final Iterable<SystemUser> result = controller.deactivatedUsers();

        verify(authz).ensureAuthenticatedUserHasAnyOf(AlSafeRoles.POWER_USER, AlSafeRoles.ADMIN);
        verify(userRepository).findByActive(false);
        assertIterableEquals(users, result);
    }

    @Test
    void ensureDeactivatedUsersReturnsEmptyWhenNoneInactive() {
        when(userRepository.findByActive(false)).thenReturn(new ArrayList<>());

        final Iterable<SystemUser> result = controller.deactivatedUsers();

        assertFalse(result.iterator().hasNext());
    }

    @Test
    void ensureDeactivatedUsersRequiresAuthorization() {
        doThrow(new UnauthorizedException("denied", user, AlSafeRoles.ADMIN))
                .when(authz).ensureAuthenticatedUserHasAnyOf(AlSafeRoles.POWER_USER, AlSafeRoles.ADMIN);

        assertThrows(UnauthorizedException.class, () -> controller.deactivatedUsers());
        verify(userRepository, never()).findByActive(anyBoolean());
    }

    @Test
    void ensureAdminCanActivateUserSuccessfully() {
        when(userRepository.save(user)).thenReturn(user);

        final SystemUser result = controller.activateUser(user);

        verify(authz).ensureAuthenticatedUserHasAnyOf(AlSafeRoles.POWER_USER, AlSafeRoles.ADMIN);
        verify(user).activate();
        verify(userRepository).save(user);
        assertSame(user, result);
    }

    @Test
    void ensureActivateDoesNotDeleteUser() {
        when(userRepository.save(user)).thenReturn(user);

        controller.activateUser(user);

        verify(userRepository).save(user);
        verify(userRepository, never()).delete(any());
    }

    @Test
    void ensureActivateRequiresAuthorization() {
        doThrow(new UnauthorizedException("denied", user, AlSafeRoles.ADMIN))
                .when(authz).ensureAuthenticatedUserHasAnyOf(AlSafeRoles.POWER_USER, AlSafeRoles.ADMIN);

        assertThrows(UnauthorizedException.class, () -> controller.activateUser(user));
        verify(user, never()).activate();
        verify(userRepository, never()).save(any());
    }
}
