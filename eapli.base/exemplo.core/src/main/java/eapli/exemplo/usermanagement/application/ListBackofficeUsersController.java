package eapli.exemplo.usermanagement.application;

import eapli.exemplo.usermanagement.domain.AlSafeRoles;
import eapli.framework.application.UseCaseController;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import eapli.framework.infrastructure.authz.application.UserManagementService;
import eapli.framework.infrastructure.authz.domain.model.Role;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;

import java.util.ArrayList;
import java.util.List;

/**
 * US033 - List backoffice users (including status) for Administrators.
 */
@UseCaseController
public class ListBackofficeUsersController {

    private final AuthorizationService authz;
    private final UserManagementService userSvc;

    public ListBackofficeUsersController() {
        this.authz = AuthzRegistry.authorizationService();
        this.userSvc = AuthzRegistry.userService();
    }

    public ListBackofficeUsersController(final AuthorizationService authz, final UserManagementService userSvc) {
        this.authz = authz;
        this.userSvc = userSvc;
    }

    public Iterable<SystemUser> backofficeUsers() {
        authz.ensureAuthenticatedUserHasAnyOf(AlSafeRoles.ADMIN, AlSafeRoles.POWER_USER);

        final List<SystemUser> backofficeUsers = new ArrayList<>();
        for (final SystemUser user : userSvc.allUsers()) {
            if (isBackofficeUser(user)) {
                backofficeUsers.add(user);
            }
        }
        return backofficeUsers;
    }

    static boolean isBackofficeUser(final SystemUser user) {
        return user.hasAny(AlSafeRoles.ADMIN, AlSafeRoles.BACKOFFICE_OPERATOR, AlSafeRoles.POWER_USER);
    }

    public static String statusOf(final SystemUser user) {
        return user.isActive() ? "ACTIVE" : "INACTIVE";
    }

    static String rolesOf(final SystemUser user) {
        final StringBuilder sb = new StringBuilder();
        for (final Role role : user.roleTypes()) {
            if (!sb.isEmpty()) {
                sb.append(", ");
            }
            sb.append(role.toString());
        }
        return sb.toString();
    }
}
