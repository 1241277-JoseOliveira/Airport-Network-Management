package eapli.exemplo.persistence.impl.jpa;

import eapli.exemplo.flightplanmanagement.domain.FlightPlan;
import eapli.exemplo.flightplanmanagement.repositories.FlightPlanRepository;

class JpaFlightPlanRepository extends BaseJpaRepositoryBase<FlightPlan, Long, Long>
        implements FlightPlanRepository {
    JpaFlightPlanRepository(String puname) { super(puname, "id"); }
    JpaFlightPlanRepository() { super("id"); }
}
