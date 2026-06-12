package eapli.exemplo.flightmanagement.repositories;

import eapli.exemplo.aircraftmanagement.domain.Aircraft;
import eapli.exemplo.flightmanagement.domain.Flight;
import eapli.framework.domain.repositories.DomainRepository;

public interface FlightRepository extends DomainRepository<Long, Flight> {

    boolean existsPendingFlightsForAircraft(Aircraft aircraft);
    /**
     * Specialized Finder (Ubiquitous Language): checks whether a pilot has any
     * flights assigned whose associated FlightPlan is not CANCELLED or REJECTED.
     * <p>
     * Used by US077 to enforce the business rule: a pilot cannot be deactivated
     * if they have active flight plans assigned.
     * </p>
     *
     * @param pilotUsername the system username of the pilot
     * @return true if at least one active flight assignment exists
     */
    boolean existsActiveFlightsForPilot(String pilotUsername);
}
