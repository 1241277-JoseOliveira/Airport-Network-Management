package eapli.exemplo.usermanagement.application;

import eapli.exemplo.usermanagement.domain.AlSafeRoles;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.UserManagementService;
import eapli.framework.infrastructure.authz.domain.model.Role;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ListBackofficeUsersControllerTest {

    @Mock
    private AuthorizationService authz;

    @Mock
    private UserManagementService userSvc;

    @Mock
    private SystemUser backofficeUser;

    @Mock
    private SystemUser pilotUser;

    private ListBackofficeUsersController controller;

    @BeforeEach
    void setUp() {
        controller = new ListBackofficeUsersController(authz, userSvc);
    }

    @Test
    void ensureMustBeAuthorized() {
        when(userSvc.allUsers()).thenReturn(List.of());

        controller.backofficeUsers();

        verify(authz).ensureAuthenticatedUserHasAnyOf(AlSafeRoles.ADMIN, AlSafeRoles.POWER_USER);
    }

    @Test
    void ensureReturnsOnlyBackofficeUsers() {
        when(backofficeUser.hasAny(AlSafeRoles.ADMIN, AlSafeRoles.BACKOFFICE_OPERATOR, AlSafeRoles.POWER_USER))
                .thenReturn(true);
        when(pilotUser.hasAny(AlSafeRoles.ADMIN, AlSafeRoles.BACKOFFICE_OPERATOR, AlSafeRoles.POWER_USER))
                .thenReturn(false);
        when(userSvc.allUsers()).thenReturn(Arrays.asList(backofficeUser, pilotUser));

        final Iterable<SystemUser> result = controller.backofficeUsers();

        assertIterableEquals(List.of(backofficeUser), result);
    }

    @Test
    void ensureStatusOfActiveUser() {
        when(backofficeUser.isActive()).thenReturn(true);
        assertEquals("ACTIVE", ListBackofficeUsersController.statusOf(backofficeUser));
    }

    @Test
    void ensureStatusOfInactiveUser() {
        when(backofficeUser.isActive()).thenReturn(false);
        assertEquals("INACTIVE", ListBackofficeUsersController.statusOf(backofficeUser));
    }

    @Test
    void ensureRolesAreFormatted() {
        when(backofficeUser.roleTypes()).thenReturn((Collection) List.of(AlSafeRoles.ADMIN, AlSafeRoles.BACKOFFICE_OPERATOR));
        assertEquals("ADMIN, BACKOFFICE_OPERATOR", ListBackofficeUsersController.rolesOf(backofficeUser));
    }
}
