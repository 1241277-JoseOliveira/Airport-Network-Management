package eapli.exemplo.collaboratormanagement.application;

import eapli.exemplo.collaboratormanagement.domain.Collaborator;
import eapli.exemplo.collaboratormanagement.dto.CollaboratorDTO;
import eapli.exemplo.collaboratormanagement.dto.CustomerDTO;
import eapli.exemplo.collaboratormanagement.repositories.CollaboratorRepository;
import eapli.exemplo.infrastructure.persistence.PersistenceContext;
import eapli.exemplo.usermanagement.domain.AlSafeRoles;
import eapli.framework.application.UseCaseController;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;
import eapli.framework.infrastructure.authz.domain.model.Username;
import eapli.framework.infrastructure.authz.domain.repositories.UserRepository;
import eapli.framework.time.util.CurrentTimeCalendars;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * US063 - Deactivate a customer's collaborator.
 */
@UseCaseController
public class DeactivateCustomerCollaboratorController {

    private final AuthorizationService authz;
    private final CollaboratorRepository repository;
    private final UserRepository userRepository;

    public DeactivateCustomerCollaboratorController() {
        this.authz = AuthzRegistry.authorizationService();
        this.repository = PersistenceContext.repositories().collaborators();
        this.userRepository = PersistenceContext.repositories().users();
    }

    public DeactivateCustomerCollaboratorController(final AuthorizationService authz,
                                                    final CollaboratorRepository repository,
                                                    final UserRepository userRepository) {
        this.authz = authz;
        this.repository = repository;
        this.userRepository = userRepository;
    }

    public Iterable<CustomerDTO> customersWithActiveCollaborators() {
        authz.ensureAuthenticatedUserHasAnyOf(AlSafeRoles.BACKOFFICE_OPERATOR, AlSafeRoles.ADMIN);
        return repository.findCustomersWithActiveCollaborators();
    }

    public Iterable<CollaboratorDTO> activeCollaboratorsOfCustomer(final CustomerDTO customer) {
        authz.ensureAuthenticatedUserHasAnyOf(AlSafeRoles.BACKOFFICE_OPERATOR, AlSafeRoles.ADMIN);

        final Iterable<CollaboratorDTO> baseList = repository.activeCollaboratorsOfCustomer(customer.referenceId);
        final List<CollaboratorDTO> filteredList = new ArrayList<>();
        for (final CollaboratorDTO dto : baseList) {
            final Optional<SystemUser> user = userRepository.ofIdentity(Username.valueOf(dto.systemUsername));
            if (user.isPresent() && user.get().isActive()) {
                filteredList.add(dto);
            }
        }
        return filteredList;
    }

    public Collaborator deactivateCollaborator(final CustomerDTO customer, final String systemUsername) {
        authz.ensureAuthenticatedUserHasAnyOf(AlSafeRoles.BACKOFFICE_OPERATOR, AlSafeRoles.ADMIN);

        final Collaborator collaborator = repository
                .findActiveByUsernameAndCustomer(systemUsername, customer.referenceId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Colaborador ativo não encontrado para o cliente selecionado."));

        collaborator.deactivate();
        repository.save(collaborator);

        final Optional<SystemUser> user = userRepository.ofIdentity(Username.valueOf(systemUsername));
        user.ifPresent(u -> {
            if (u.isActive()) {
                u.deactivate(CurrentTimeCalendars.now());
                userRepository.save(u);
            }
        });

        return collaborator;
    }
}
