package eapli.exemplo.airportmanagement.repositories;

import eapli.exemplo.airportmanagement.domain.Airport;
import eapli.exemplo.airportmanagement.domain.IataCode;
import eapli.framework.domain.repositories.DomainRepository;

public interface AirportRepository extends DomainRepository<IataCode, Airport> {
    // A eapli.framework já fornece o save(), findAll(), findOfIdentity(), etc.
}