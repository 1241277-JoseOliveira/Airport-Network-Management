package eapli.exemplo.flightmanagement.repositories;

import eapli.exemplo.aircraftmanagement.domain.Aircraft;
import eapli.exemplo.flightmanagement.domain.Flight;
import eapli.framework.domain.repositories.DomainRepository;

public interface FlightRepository extends DomainRepository<Long, Flight> {

    boolean existsPendingFlightsForAircraft(Aircraft aircraft);
}
