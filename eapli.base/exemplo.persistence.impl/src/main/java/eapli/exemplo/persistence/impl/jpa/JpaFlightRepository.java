package eapli.exemplo.persistence.impl.jpa;

import eapli.exemplo.Application;
import eapli.exemplo.aircraftmanagement.domain.Aircraft;
import eapli.exemplo.flightmanagement.domain.Flight;
import eapli.exemplo.flightmanagement.domain.FlightStatus;
import eapli.exemplo.flightmanagement.repositories.FlightRepository;
import eapli.framework.domain.repositories.TransactionalContext;
import eapli.framework.infrastructure.repositories.impl.jpa.JpaAutoTxRepository;
import jakarta.persistence.TypedQuery;

public class JpaFlightRepository
        extends JpaAutoTxRepository<Flight, Long, Long>
        implements FlightRepository {

    public JpaFlightRepository(final TransactionalContext autoTx) {
        super(autoTx, "id");
    }

    public JpaFlightRepository(final String puname) {
        super(puname, Application.settings().getExtendedPersistenceProperties(), "id");
    }

    @Override
    public boolean existsPendingFlightsForAircraft(final Aircraft aircraft) {
        final TypedQuery<Long> q = entityManager().createQuery(
                "SELECT COUNT(f) FROM Flight f WHERE f.aircraft = :aircraft AND f.status = :status",
                Long.class);
        q.setParameter("aircraft", aircraft);
        q.setParameter("status", FlightStatus.PENDING);
        return q.getSingleResult() > 0;
    }
    @Override
    public boolean existsActiveFlightsForPilot(final String pilotUsername) {
        // Flight does not currently hold a pilotUsername field.
        // Until that association is modelled, no flights can be linked to a pilot.
        return false;
    }
}
