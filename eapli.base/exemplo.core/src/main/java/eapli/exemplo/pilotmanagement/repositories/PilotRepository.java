package eapli.exemplo.pilotmanagement.repositories;

import eapli.exemplo.pilotmanagement.domain.Pilot;
import eapli.framework.domain.repositories.DomainRepository;
import java.util.Optional;

public interface PilotRepository extends DomainRepository<Long, Pilot> {
    Optional<Pilot> findByUsername(String username);
}
