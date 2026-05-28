package eapli.exemplo.persistence.impl.inmemory;

import eapli.exemplo.pilotmanagement.domain.Pilot;
import eapli.exemplo.pilotmanagement.repositories.PilotRepository;
import eapli.framework.infrastructure.repositories.impl.inmemory.InMemoryDomainRepository;
import java.util.Optional;

public class InMemoryPilotRepository extends InMemoryDomainRepository<Pilot, Long> implements PilotRepository {

    static {
        InMemoryInitializer.init();
    }

    public InMemoryPilotRepository() {
        super(Pilot::identity);
    }

    @Override
    public Optional<Pilot> findByUsername(final String username) {
        return matchOne(pilot -> pilot.systemUsername().equals(username));
    }
}
