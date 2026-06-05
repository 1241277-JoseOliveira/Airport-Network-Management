package eapli.exemplo.persistence.impl.jpa;

import eapli.exemplo.aircraftmanagement.domain.AircraftModel;
import eapli.exemplo.aircraftmanagement.repositories.AircraftModelRepository;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class JpaAircraftModelRepository extends BaseJpaRepositoryBase<AircraftModel, Long, Long> implements AircraftModelRepository {

    public JpaAircraftModelRepository() {
        super("id");
    }

    @Override
    public Optional<AircraftModel> findByModelNameAndManufacturer(String modelName, String manufacturer) {
        final Map<String, Object> params = new HashMap<>();
        params.put("name", modelName);
        params.put("manuf", manufacturer);
        return matchOne("e.modelName = :name AND e.manufacturer = :manuf", params);
    }
}