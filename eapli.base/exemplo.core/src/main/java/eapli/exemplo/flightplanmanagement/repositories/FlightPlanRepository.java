package eapli.exemplo.flightplanmanagement.repositories;

import eapli.exemplo.flightplanmanagement.domain.FlightPlan;
import eapli.framework.domain.repositories.DomainRepository;

/**
 * Repositório de FlightPlan.
 * A eapli.framework já fornece os métodos base: save(), findAll(), ofIdentity(), etc.
 */
public interface FlightPlanRepository extends DomainRepository<Long, FlightPlan> {
    // Métodos adicionais de query podem ser adicionados aqui no futuro
    // (ex: findByFlightDesignator, findByStatus, etc.)
}
