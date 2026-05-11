package eapli.exemplo.persistence.impl.jpa;

import eapli.exemplo.Application;
import eapli.exemplo.collaboratormanagement.domain.Collaborator;
import eapli.exemplo.collaboratormanagement.repositories.CollaboratorRepository;
import eapli.framework.domain.repositories.TransactionalContext;
import eapli.framework.infrastructure.repositories.impl.jpa.JpaAutoTxRepository;

public class JpaCollaboratorRepository
        extends JpaAutoTxRepository<Collaborator, Long, Long>
        implements CollaboratorRepository {

    public JpaCollaboratorRepository(final TransactionalContext autoTx) {
        super(autoTx, "id");
    }

    public JpaCollaboratorRepository(final String puname) {
        super(puname, Application.settings().getExtendedPersistenceProperties(), "id");
    }
}