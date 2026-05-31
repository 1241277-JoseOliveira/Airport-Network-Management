package eapli.exemplo.persistence.impl.inmemory;

import eapli.exemplo.companymanagement.domain.IataCode;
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

    /**
     * Specialized Finder: returns all pilots whose company IATA code matches.
     * Uses the InMemory match() with a lambda that compares Value Objects.
     */
    @Override
    public Iterable<Pilot> findByCompanyIataCode(final IataCode companyIataCode) {
        return match(pilot -> pilot.companyIataCode().equals(companyIataCode));
    }
}

