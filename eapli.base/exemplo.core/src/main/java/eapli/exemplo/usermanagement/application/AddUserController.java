package eapli.exemplo.usermanagement.application;

import java.util.Set;

import eapli.exemplo.usermanagement.domain.AlSafeRoles;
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
import eapli.framework.infrastructure.authz.domain.model.Username;
import eapli.framework.time.util.CurrentTimeCalendars;

@UseCaseController
public class AddUserController {

    private final AuthorizationService authz;
    private final UserManagementService userSvc;

    // Construtor normal para a aplicação
    public AddUserController() {
        this.authz = AuthzRegistry.authorizationService();
        this.userSvc = AuthzRegistry.userService();
    }

    // Construtor extra APENAS PARA OS TESTES (Injeção de Dependências)
    public AddUserController(AuthorizationService authz, UserManagementService userSvc) {
        this.authz = authz;
        this.userSvc = userSvc;
    }

    public SystemUser addUser(String username, String password, String firstName, String lastName,
                              String email, Set<Role> roles) {
        authz.ensureAuthenticatedUserHasAnyOf(AlSafeRoles.POWER_USER, AlSafeRoles.ADMIN);

        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Username is required.");
        }
        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("Email is required.");
        }

        final String cleanUsername = username.trim();
        final String cleanEmail = email.trim();

        if (!isValidEmail(cleanEmail)) {
            throw new IllegalArgumentException("Invalid email format.");
        }
        if (isUsernameExists(cleanUsername)) {
            throw new IllegalArgumentException("Username already exists.");
        }
        if (isEmailExists(cleanEmail)) {
            throw new IllegalArgumentException("Email already exists.");
        }

        return userSvc.registerNewUser(cleanUsername, password, firstName, lastName, cleanEmail, roles);
    }

    public boolean isUsernameExists(final String username) {
        if (username == null || username.trim().isEmpty()) {
            return false;
        }
        final String cleanUsername = username.trim();
        return userSvc.userOfIdentity(Username.valueOf(cleanUsername)).isPresent();
    }

    public boolean isValidEmail(final String email) {
        if (email == null) {
            return false;
        }
        return email.trim().matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    }

    public boolean isEmailExists(final String email) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        final String cleanEmail = email.trim();
        for (SystemUser su : userSvc.allUsers()) {
            if (su.email().toString().equalsIgnoreCase(cleanEmail)) {
                return true;
            }
        }
        return false;
    }
}