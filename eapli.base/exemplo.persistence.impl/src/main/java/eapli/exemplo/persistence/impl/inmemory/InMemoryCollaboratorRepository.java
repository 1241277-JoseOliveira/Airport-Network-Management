package eapli.exemplo.persistence.impl.inmemory;

import eapli.exemplo.collaboratormanagement.domain.Collaborator;
import eapli.exemplo.collaboratormanagement.dto.CollaboratorDTO;
import eapli.exemplo.collaboratormanagement.dto.CustomerDTO;
import eapli.exemplo.collaboratormanagement.repositories.CollaboratorRepository;
import eapli.framework.infrastructure.repositories.impl.inmemory.InMemoryDomainRepository;

public class InMemoryCollaboratorRepository
        extends InMemoryDomainRepository<Collaborator, Long>
        implements CollaboratorRepository {

    static {
        InMemoryInitializer.init();
    }

    @Override
    public Iterable<CustomerDTO> findCustomersWithCollaborators() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public Iterable<CollaboratorDTO> activeCollaboratorsOfCustomer(String customerId) {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}