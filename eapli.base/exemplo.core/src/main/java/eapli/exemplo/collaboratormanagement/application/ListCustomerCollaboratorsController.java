package eapli.exemplo.collaboratormanagement.application;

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

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Controller focado puramente em Reporting para a US062.
 * Segue estritamente a regra de não expor Aggregates à Presentation (UI).
 * O fluxo consiste em obter DTOs do repositório e devolvê-los.
 */
@UseCaseController
public class ListCustomerCollaboratorsController {

    private final AuthorizationService authz;
    private final CollaboratorRepository repository;
    private final UserRepository userRepository;

    public ListCustomerCollaboratorsController() {
        this.authz = AuthzRegistry.authorizationService();
        this.repository = PersistenceContext.repositories().collaborators();
        this.userRepository = PersistenceContext.repositories().users();
    }

    public ListCustomerCollaboratorsController(final AuthorizationService authz, final CollaboratorRepository repository, final UserRepository userRepository) {
        this.authz = authz;
        this.repository = repository;
        this.userRepository = userRepository;
    }

    /**
     * Obtém a lista de clientes (DTOs) que têm colaboradores, para seleção na UI.
     */
    public Iterable<CustomerDTO> customers() {
        // Segurança Primeiro: Apenas um BACKOFFICE_OPERATOR (ou ADMIN) pode aceder a esta listagem
        authz.ensureAuthenticatedUserHasAnyOf(AlSafeRoles.BACKOFFICE_OPERATOR, AlSafeRoles.ADMIN);
        
        return repository.findCustomersWithCollaborators();
    }

    /**
     * Obtém os colaboradores ativos de um cliente específico.
     * Cruza a informação de ativo do Colaborador com o ativo do SystemUser associado.
     * @param customer O DTO que representa o cliente selecionado.
     */
    public Iterable<CollaboratorDTO> collaboratorsOfCustomer(CustomerDTO customer) {
        authz.ensureAuthenticatedUserHasAnyOf(AlSafeRoles.BACKOFFICE_OPERATOR, AlSafeRoles.ADMIN);
        
        // Passamos o identificador extraído do DTO ao repositório
        Iterable<CollaboratorDTO> baseList = repository.activeCollaboratorsOfCustomer(customer.referenceId);
        
        // Filtragem para garantir que não listamos colaboradores cujos utilizadores de sistema foram desativados!
        List<CollaboratorDTO> filteredList = new ArrayList<>();
        for (CollaboratorDTO dto : baseList) {
            Optional<SystemUser> optUser = userRepository.ofIdentity(Username.valueOf(dto.systemUsername));
            if (optUser.isPresent() && optUser.get().isActive()) {
                filteredList.add(dto);
            }
        }
        
        return filteredList;
    }
}
