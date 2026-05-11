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

    private final AuthorizationService authz = AuthzRegistry.authorizationService();
    private final UserManagementService userSvc = AuthzRegistry.userService();
    private final CollaboratorRepository repo = PersistenceContext.repositories().collaborators();

    public Collaborator addCollaborator(String username, String password, String firstName, String lastName,
                                        String email, String employerId, CustomerType type,
                                        String positionTitle, LocalDate clearanceDate) {

        // 1. Garantir que quem está a fazer isto é o Backoffice Operator
        authz.ensureAuthenticatedUserHasAnyOf(AlSafeRoles.BACKOFFICE_OPERATOR, AlSafeRoles.ADMIN);

        // 2. Criar o Utilizador do Sistema (EAPLI Framework)
        Set<Role> roles = new HashSet<>();
        roles.add(AlSafeRoles.CUSTOMER_COLLABORATOR); // A Role que criaste no Passo 1

        // A framework vai validar se o email é válido, se a password tem força suficiente, etc.
        SystemUser sysUser = userSvc.registerNewUser(username, password, firstName, lastName, email, roles);

        // 3. Criar os nossos Value Objects com os dados recolhidos
        EmployerReference employer = new EmployerReference(employerId, type);
        Position position = new Position(positionTitle);
        SecurityClearance clearance = new SecurityClearance(clearanceDate);

        // 4. Criar a entidade do domínio
        // Guardamos o username que a framework gerou para garantir que batem certo
        Collaborator collaborator = new Collaborator(sysUser.username().toString(), employer, position, clearance);

        // 5. Guardar na nossa Base de Dados
        return repo.save(collaborator);
    }
}