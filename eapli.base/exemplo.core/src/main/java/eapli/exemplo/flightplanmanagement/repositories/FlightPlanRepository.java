package eapli.exemplo.flightplanmanagement.repositories;

import eapli.exemplo.flightplanmanagement.domain.FlightPlan;
import eapli.framework.domain.repositories.DomainRepository;

import eapli.exemplo.aircraftmanagement.domain.AircraftRegistration;

import eapli.framework.infrastructure.authz.domain.model.Username;

/**
 * Repositório de FlightPlan.
 * A eapli.framework já fornece os métodos base: save(), findAll(), ofIdentity(), etc.
 */
public interface FlightPlanRepository extends DomainRepository<Long, FlightPlan> {
    
    /**
     * Checks if there are any pending flight plans for a given aircraft registration.
     */
    boolean existsPendingFlightPlansForAircraft(AircraftRegistration registration);

    /**
     * Checks if there are any active flight plans for a given pilot.
     */
    boolean existsActiveFlightPlansForPilot(Username pilotUsername);
}
