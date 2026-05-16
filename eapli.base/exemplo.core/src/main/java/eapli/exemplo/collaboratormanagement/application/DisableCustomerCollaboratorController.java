package eapli.exemplo.collaboratormanagement.application;

import eapli.exemplo.aircraftmanagement.domain.Aircraft;
import eapli.exemplo.collaboratormanagement.domain.Collaborator;
import eapli.exemplo.collaboratormanagement.dto.CollaboratorDTO;
import eapli.exemplo.collaboratormanagement.dto.CustomerDTO;
import eapli.exemplo.collaboratormanagement.repositories.CollaboratorRepository;
import eapli.exemplo.infrastructure.persistence.PersistenceContext;
import eapli.exemplo.usermanagement.domain.AlSafeRoles;
import eapli.framework.application.UseCaseController;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import eapli.framework.infrastructure.authz.domain.repositories.UserRepository;

import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@UseCaseController
public class DisableCustomerCollaboratorController {
    private final AuthorizationService authz;
    private final CollaboratorRepository repository;

    public DisableCustomerCollaboratorController() {
        this.authz = AuthzRegistry.authorizationService();
        this.repository = PersistenceContext.repositories().collaborators();
    }

    public DisableCustomerCollaboratorController(final AuthorizationService authz, final CollaboratorRepository repository) {
        this.authz = authz;
        this.repository = repository;
    }

    public Map.Entry<String, Boolean> DisableCollaborator(Long collaboratorID, String customerID)
    {
        authz.ensureAuthenticatedUserHasAnyOf(AlSafeRoles.BACKOFFICE_OPERATOR, AlSafeRoles.ADMIN);

        Iterable<Collaborator> collaborators = repository.findAll();
        List<Collaborator> allCollaborators = new ArrayList<>();
        collaborators.forEach(allCollaborators::add);

        if(allCollaborators.isEmpty())
            return new AbstractMap.SimpleEntry<>("There are no available collaborators!", false);

        boolean collaboratorExists = false;
        boolean disabled = false;
        for(Collaborator c : allCollaborators)
        {
            if(c.identity().equals(collaboratorID))
            {
                collaboratorExists = true;
                if(c.customerReferenceId().equals(customerID))
                {
                    c.toggleActive(false);
                    disabled = true;
                }
            }
        }

        if(!collaboratorExists)
            return new AbstractMap.SimpleEntry<>("No collaborator of ID: " + collaboratorID, false);

        if(!disabled)
            return new AbstractMap.SimpleEntry<>("Customer doesn't have collaborator of ID: " + collaboratorID, false);

        return new AbstractMap.SimpleEntry<>("Collaborator disabled successfully!", true);
    }
}
