package eapli.exemplo.persistence.impl.jpa;

import eapli.exemplo.pilotmanagement.domain.Pilot;
import eapli.exemplo.pilotmanagement.repositories.PilotRepository;
import eapli.framework.domain.repositories.TransactionalContext;
import eapli.framework.infrastructure.repositories.impl.jpa.JpaAutoTxRepository;
import java.util.Optional;

public class JpaPilotRepository extends JpaAutoTxRepository<Pilot, Long, Long> implements PilotRepository {

    public JpaPilotRepository(final TransactionalContext autoTx) {
        super(autoTx, "id");
    }

    public JpaPilotRepository(final String puname) {
        super(puname, eapli.exemplo.Application.settings().getExtendedPersistenceProperties(), "id");
    }

    @Override
    public Optional<Pilot> findByUsername(final String username) {
        final var query = entityManager().createQuery(
                "SELECT p FROM Pilot p WHERE p.systemUsername = :username",
                Pilot.class);
        query.setParameter("username", username);
        try {
            return Optional.of(query.getSingleResult());
        } catch (jakarta.persistence.NoResultException e) {
            return Optional.empty();
        }
    }
}
