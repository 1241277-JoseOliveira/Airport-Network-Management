package eapli.exemplo.collaboratormanagement.repositories;

import eapli.exemplo.collaboratormanagement.domain.Collaborator;
import eapli.exemplo.collaboratormanagement.dto.CollaboratorDTO;
import eapli.exemplo.collaboratormanagement.dto.CustomerDTO;
import eapli.framework.domain.repositories.DomainRepository;

import java.util.Optional;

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

    /**
     * Retorna clientes que têm pelo menos um colaborador ativo.
     */
    Iterable<CustomerDTO> findCustomersWithActiveCollaborators();

    /**
     * Obtém um colaborador ativo pelo username e cliente.
     */
    Optional<Collaborator> findActiveByUsernameAndCustomer(String systemUsername, String customerId);

    /**
     * Obtém um colaborador ativo pelo username.
     */
    Optional<Collaborator> findByUsername(String systemUsername);
}