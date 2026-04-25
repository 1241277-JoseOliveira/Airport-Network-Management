package eapli.exemplo.persistence.impl.inmemory;

import eapli.exemplo.airportmanagement.domain.Airport;
import eapli.exemplo.airportmanagement.domain.IataCode;
import eapli.exemplo.airportmanagement.repositories.AirportRepository;
import eapli.framework.infrastructure.repositories.impl.inmemory.InMemoryDomainRepository;

public class InMemoryAirportRepository extends InMemoryDomainRepository<Airport, IataCode>
        implements AirportRepository {

    static {
        InMemoryInitializer.init();
    }
}
