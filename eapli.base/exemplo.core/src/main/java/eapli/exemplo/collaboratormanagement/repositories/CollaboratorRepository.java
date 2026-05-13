package eapli.exemplo.collaboratormanagement.repositories;

import eapli.exemplo.collaboratormanagement.domain.Collaborator;
import eapli.exemplo.collaboratormanagement.dto.CollaboratorDTO;
import eapli.exemplo.collaboratormanagement.dto.CustomerDTO;
import eapli.framework.domain.repositories.DomainRepository;

public interface CollaboratorRepository extends DomainRepository<Long, Collaborator> {
    
    /**
     * Retorna os clientes que têm colaboradores registados (na forma de DTO).
     * @return Iterable de CustomerDTO
     */
    Iterable<CustomerDTO> findCustomersWithCollaborators();

    /**
     * Retorna os colaboradores ativos de um cliente específico (na forma de DTO).
     * @param customerId o identificador único do cliente (EmployerReference)
     * @return Iterable de CollaboratorDTO
     */
    Iterable<CollaboratorDTO> activeCollaboratorsOfCustomer(String customerId);
}