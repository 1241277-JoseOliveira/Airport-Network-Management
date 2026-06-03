package eapli.exemplo.persistence.impl.inmemory;

import eapli.exemplo.flightplanmanagement.domain.FlightRoute;
import eapli.exemplo.flightplanmanagement.repositories.FlightRouteRepository;
import eapli.framework.infrastructure.repositories.impl.inmemory.InMemoryDomainRepository;

public class InMemoryFlightRouteRepository extends InMemoryDomainRepository<FlightRoute, Long>
        implements FlightRouteRepository {

    static {
        InMemoryInitializer.init();
    }
}
