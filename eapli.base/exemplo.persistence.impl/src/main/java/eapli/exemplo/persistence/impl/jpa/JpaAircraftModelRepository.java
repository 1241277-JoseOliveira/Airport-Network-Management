package eapli.exemplo.persistence.impl.jpa;

import eapli.exemplo.aircraftmanagement.domain.AircraftModel;
import eapli.exemplo.aircraftmanagement.repositories.AircraftModelRepository;

public class JpaAircraftModelRepository extends BaseJpaRepositoryBase<AircraftModel, Long, Long> implements AircraftModelRepository {

    public JpaAircraftModelRepository() {
        super("id");
    }
}