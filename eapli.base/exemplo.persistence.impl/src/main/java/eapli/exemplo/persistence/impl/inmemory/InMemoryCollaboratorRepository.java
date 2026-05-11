package eapli.exemplo.persistence.impl.inmemory;

import eapli.exemplo.collaboratormanagement.domain.Collaborator;
import eapli.exemplo.collaboratormanagement.repositories.CollaboratorRepository;
import eapli.framework.infrastructure.repositories.impl.inmemory.InMemoryDomainRepository;

public class InMemoryCollaboratorRepository
        extends InMemoryDomainRepository<Collaborator, Long>
        implements CollaboratorRepository {

    static {
        InMemoryInitializer.init();
    }
}