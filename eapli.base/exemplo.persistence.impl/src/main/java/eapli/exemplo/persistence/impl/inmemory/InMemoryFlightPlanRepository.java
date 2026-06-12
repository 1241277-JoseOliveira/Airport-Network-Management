package eapli.exemplo.persistence.impl.inmemory;

import eapli.exemplo.flightplanmanagement.domain.FlightPlan;
import eapli.exemplo.flightplanmanagement.domain.FlightPlanStatus;
import eapli.exemplo.flightplanmanagement.repositories.FlightPlanRepository;
import eapli.framework.infrastructure.repositories.impl.inmemory.InMemoryDomainRepository;

import eapli.exemplo.aircraftmanagement.domain.AircraftRegistration;

public class InMemoryFlightPlanRepository
        extends InMemoryDomainRepository<FlightPlan, Long>
        implements FlightPlanRepository {

    static {
        InMemoryInitializer.init();
    }

    @Override
    public boolean existsPendingFlightPlansForAircraft(AircraftRegistration registration) {
        return match(e -> e.aircraft() != null && 
                          e.aircraft().equals(registration) && 
                          e.status() != FlightPlanStatus.REJECTED)
               .iterator().hasNext();
    }
}
