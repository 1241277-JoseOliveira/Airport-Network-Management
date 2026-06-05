package eapli.exemplo.persistence.impl.inmemory;

import eapli.exemplo.aircraftmanagement.domain.AircraftModel;
import eapli.exemplo.aircraftmanagement.repositories.AircraftModelRepository;
import eapli.framework.infrastructure.repositories.impl.inmemory.InMemoryDomainRepository;

import java.util.Optional;

public class InMemoryAircraftModelRepository extends InMemoryDomainRepository<AircraftModel, Long> implements AircraftModelRepository {

    static {
        InMemoryInitializer.init();
    }

    public InMemoryAircraftModelRepository() {
        super(AircraftModel::identity);
    }

    @Override
    public Optional<AircraftModel> findByModelNameAndManufacturer(String modelName, String manufacturer) {
        return matchOne(e -> e.modelName().equals(modelName) && e.manufacturer().equals(manufacturer));
    }
}