package eapli.exemplo.persistence.impl.jpa;

import eapli.exemplo.Application;
import eapli.exemplo.aircraftmanagement.domain.Aircraft;
import eapli.exemplo.aircraftmanagement.domain.AircraftRegistration;
import eapli.exemplo.aircraftmanagement.repositories.AircraftRepository;
import eapli.framework.domain.repositories.TransactionalContext;
import eapli.framework.infrastructure.repositories.impl.jpa.JpaAutoTxRepository;

public class JpaAircraftRepository
        extends JpaAutoTxRepository<Aircraft, AircraftRegistration, AircraftRegistration>
        implements AircraftRepository {

    public JpaAircraftRepository(final TransactionalContext autoTx) {
        super(autoTx, "registration");
    }

    public JpaAircraftRepository(final String puname) {
        super(puname, Application.settings().getExtendedPersistenceProperties(), "registration");
    }
}