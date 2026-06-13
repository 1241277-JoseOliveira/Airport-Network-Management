package eapli.exemplo.persistence.impl.jpa;

import eapli.exemplo.flightplanmanagement.domain.FlightPlan;
import eapli.exemplo.flightplanmanagement.repositories.FlightPlanRepository;

import eapli.exemplo.aircraftmanagement.domain.AircraftRegistration;
import eapli.exemplo.flightplanmanagement.domain.FlightPlanStatus;
import jakarta.persistence.TypedQuery;

import eapli.framework.infrastructure.authz.domain.model.Username;

class JpaFlightPlanRepository extends BaseJpaRepositoryBase<FlightPlan, Long, Long>
        implements FlightPlanRepository {
    JpaFlightPlanRepository(String puname) { super(puname, "id"); }
    JpaFlightPlanRepository() { super("id"); }

    @Override
    public boolean existsPendingFlightPlansForAircraft(AircraftRegistration registration) {
        final TypedQuery<Long> query = entityManager().createQuery(
                "SELECT COUNT(f) FROM FlightPlan f WHERE f.aircraftRegistration = :reg AND f.status <> :status", Long.class);
        query.setParameter("reg", registration);
        query.setParameter("status", FlightPlanStatus.REJECTED);
        return query.getSingleResult() > 0;
    }

    @Override
    public boolean existsActiveFlightPlansForPilot(Username pilotUsername) {
        final TypedQuery<Long> query = entityManager().createQuery(
                "SELECT COUNT(f) FROM FlightPlan f WHERE f.pilotUsername = :pilot AND f.status <> :status", Long.class);
        query.setParameter("pilot", pilotUsername);
        query.setParameter("status", FlightPlanStatus.REJECTED);
        return query.getSingleResult() > 0;
    }
}
