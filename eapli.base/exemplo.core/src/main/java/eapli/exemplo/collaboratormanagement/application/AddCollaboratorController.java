package eapli.exemplo.collaboratormanagement.application;

import eapli.exemplo.collaboratormanagement.domain.*;
import eapli.exemplo.collaboratormanagement.repositories.CollaboratorRepository;
import eapli.exemplo.infrastructure.persistence.PersistenceContext;
import eapli.exemplo.usermanagement.domain.AlSafeRoles;
import eapli.framework.application.UseCaseController;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import eapli.framework.infrastructure.authz.application.UserManagementService;
import eapli.framework.infrastructure.authz.domain.model.Role;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

@UseCaseController
public class AddCollaboratorController {

    private final AuthorizationService authz;
    private final UserManagementService userSvc;
    private final CollaboratorRepository repo;

    // Construtor vazio usado pela UI (vai buscar os serviços reais)
    public AddCollaboratorController() {
        this.authz = AuthzRegistry.authorizationService();
        this.userSvc = AuthzRegistry.userService();
        this.repo = PersistenceContext.repositories().collaborators();
    }

    // Construtor com parâmetros usado pelos Testes (permite injetar os Mocks)
    public AddCollaboratorController(AuthorizationService authz, UserManagementService userSvc, CollaboratorRepository repo) {
        this.authz = authz;
        this.userSvc = userSvc;
        this.repo = repo;
    }

    public Collaborator addCollaborator(String username, String password, String firstName, String lastName,
                                        String email, String phoneNumber, String employerId, CustomerType type,
                                        String positionTitle, LocalDate clearanceDate) {
        // ... (O resto do teu código do método addCollaborator fica exatamente igual!)

        authz.ensureAuthenticatedUserHasAnyOf(AlSafeRoles.BACKOFFICE_OPERATOR, AlSafeRoles.ADMIN, AlSafeRoles.POWER_USER);

        Set<Role> roles = new HashSet<>();
        roles.add(AlSafeRoles.CUSTOMER_COLLABORATOR);

        SystemUser sysUser = userSvc.registerNewUser(username, password, firstName, lastName, email, roles);

        EmployerReference employer = new EmployerReference(employerId, type);
        Position position = new Position(positionTitle);
        SecurityClearance clearance = new SecurityClearance(clearanceDate);

        Collaborator collaborator = new Collaborator(
                sysUser.username().toString(), employer, position, clearance, email, phoneNumber);

        return repo.save(collaborator);
    }
}