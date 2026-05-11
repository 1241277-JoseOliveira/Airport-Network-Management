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
        // O resto do teu código continua igualzinho aqui para baixo...
        authz.ensureAuthenticatedUserHasAnyOf(AlSafeRoles.POWER_USER, AlSafeRoles.ADMIN);
        return userSvc.registerNewUser(username, password, firstName, lastName, email, roles);
    }
}