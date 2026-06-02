package eapli.exemplo.persistence.impl.jpa;

import eapli.exemplo.aircraftmanagement.domain.AircraftModel;
import eapli.exemplo.aircraftmanagement.repositories.AircraftModelRepository;

public class JpaAircraftModelRepository extends BaseJpaRepositoryBase<AircraftModel, Long, Long> implements AircraftModelRepository {

    public JpaAircraftModelRepository(String puname) {
        super(puname, "id");
    }

    public JpaAircraftModelRepository(String puname, java.util.Map<String, Object> properties) {
        super(puname, properties, "id");
    }

    public JpaAircraftModelRepository() {
        super("id");
    }
}