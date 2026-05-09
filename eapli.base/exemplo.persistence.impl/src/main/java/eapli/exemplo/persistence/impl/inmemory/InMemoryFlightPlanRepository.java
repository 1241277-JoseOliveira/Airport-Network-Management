package eapli.exemplo.persistence.impl.inmemory;

import eapli.exemplo.flightplanmanagement.domain.FlightPlan;
import eapli.exemplo.flightplanmanagement.repositories.FlightPlanRepository;
import eapli.framework.infrastructure.repositories.impl.inmemory.InMemoryDomainRepository;

public class InMemoryFlightPlanRepository extends InMemoryDomainRepository<FlightPlan, Long>
        implements FlightPlanRepository {

    static {
        InMemoryInitializer.init();
    }
}
