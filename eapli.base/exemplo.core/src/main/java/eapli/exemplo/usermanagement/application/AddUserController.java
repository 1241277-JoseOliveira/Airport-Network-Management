package eapli.exemplo.usermanagement.application;

import java.util.Set;

import eapli.exemplo.usermanagement.domain.AlSafeUser;
import eapli.exemplo.usermanagement.domain.ExemploRoles;
import eapli.exemplo.usermanagement.repositories.AlSafeUserRepository;
import eapli.exemplo.infrastructure.persistence.PersistenceContext;
import eapli.framework.application.UseCaseController;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import eapli.framework.infrastructure.authz.application.UserManagementService;
import eapli.framework.infrastructure.authz.domain.model.Role;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;
import eapli.framework.time.util.CurrentTimeCalendars;

@UseCaseController
public class AddUserController {

    private final AuthorizationService authz = AuthzRegistry.authorizationService();
    private final UserManagementService userSvc = AuthzRegistry.userService();
    private final AlSafeUserRepository alSafeUserRepository = PersistenceContext.repositories().alSafeUsers();

    public Role[] getRoleTypes() {
        return ExemploRoles.nonUserValues();
    }

    public AlSafeUser addUser(final String username, final String password, final String firstName,
                              final String lastName, final String email, final String phoneNumber, final Set<Role> roles) {

        authz.ensureAuthenticatedUserHasAnyOf(ExemploRoles.POWER_USER, ExemploRoles.ADMIN);

        SystemUser sysUser = userSvc.registerNewUser(username, password, firstName, lastName, email, roles, CurrentTimeCalendars.now());

        AlSafeUser newUser = new AlSafeUser(sysUser, phoneNumber);

        return alSafeUserRepository.save(newUser);
    }
}