package eapli.exemplo.persistence.impl.inmemory;

import eapli.exemplo.aircraftmanagement.domain.Aircraft;
import eapli.exemplo.flightmanagement.domain.Flight;
import eapli.exemplo.flightmanagement.repositories.FlightRepository;
import eapli.framework.infrastructure.repositories.impl.inmemory.InMemoryDomainRepository;

public class InMemoryFlightRepository
        extends InMemoryDomainRepository<Flight, Long>
        implements FlightRepository {

    static {
        InMemoryInitializer.init();
    }

    @Override
    public boolean existsPendingFlightsForAircraft(final Aircraft aircraft) {
        for (final Flight flight : findAll()) {
            if (flight.aircraft().sameAs(aircraft) && flight.isPending()) {
                return true;
            }
        }
        return false;
    }
    @Override
    public boolean existsActiveFlightsForPilot(final String pilotUsername) {
        // Flight does not currently hold a pilotUsername field.
        // Until that association is modelled, no flights can be linked to a pilot.
        return false;
    }
}
