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
class DeactivateUserControllerTest {

    @Mock
    private AuthorizationService authz;

    @Mock
    private UserRepository userRepository;

    @Mock
    private SystemUser user;

    private DeactivateUserController controller;

    @BeforeEach
    void setUp() {
        controller = new DeactivateUserController(authz, userRepository);
    }

    @Test
    void ensureAdminCanGetActiveUsers() {
        final List<SystemUser> users = List.of(user);
        when(userRepository.findByActive(true)).thenReturn(users);

        final Iterable<SystemUser> result = controller.activeUsers();

        verify(authz).ensureAuthenticatedUserHasAnyOf(AlSafeRoles.POWER_USER, AlSafeRoles.ADMIN);
        verify(userRepository).findByActive(true);
        assertIterableEquals(users, result);
    }

    @Test
    void ensureActiveUsersReturnsEmptyWhenNoActiveUsers() {
        when(userRepository.findByActive(true)).thenReturn(new ArrayList<>());

        final Iterable<SystemUser> result = controller.activeUsers();

        assertFalse(result.iterator().hasNext());
    }

    @Test
    void ensureActiveUsersRequiresAuthorization() {
        doThrow(new UnauthorizedException("denied", user, AlSafeRoles.ADMIN))
                .when(authz).ensureAuthenticatedUserHasAnyOf(AlSafeRoles.POWER_USER, AlSafeRoles.ADMIN);

        assertThrows(UnauthorizedException.class, () -> controller.activeUsers());
        verify(userRepository, never()).findByActive(anyBoolean());
    }

    @Test
    void ensureAdminCanDeactivateUserSuccessfully() {
        when(userRepository.save(user)).thenReturn(user);

        final SystemUser result = controller.deactivateUser(user);

        verify(authz).ensureAuthenticatedUserHasAnyOf(AlSafeRoles.POWER_USER, AlSafeRoles.ADMIN);
        verify(user).deactivate(any());
        verify(userRepository).save(user);
        assertSame(user, result);
    }

    @Test
    void ensureDeactivateDoesNotDeleteUser() {
        when(userRepository.save(user)).thenReturn(user);

        controller.deactivateUser(user);

        verify(userRepository).save(user);
        verify(userRepository, never()).delete(any());
    }

    @Test
    void ensureDeactivateRequiresAuthorization() {
        doThrow(new UnauthorizedException("denied", user, AlSafeRoles.ADMIN))
                .when(authz).ensureAuthenticatedUserHasAnyOf(AlSafeRoles.POWER_USER, AlSafeRoles.ADMIN);

        assertThrows(UnauthorizedException.class, () -> controller.deactivateUser(user));
        verify(user, never()).deactivate(any());
        verify(userRepository, never()).save(any());
    }
}
