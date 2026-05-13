package eapli.exemplo.persistence.impl.inmemory;

import eapli.exemplo.aircraftmanagement.domain.AircraftEngineModel;
import eapli.exemplo.aircraftmanagement.repositories.AircraftEngineModelRepository;
import eapli.framework.infrastructure.repositories.impl.inmemory.InMemoryDomainRepository;

import java.util.ArrayList;
import java.util.List;

public class InMemoryAircraftEngineModelRepository 
    extends InMemoryDomainRepository<AircraftEngineModel, Long> 
    implements AircraftEngineModelRepository {

    static {
        InMemoryInitializer.init();
    }

    @Override
    public Iterable<AircraftEngineModel> findByNameAndManufacturer(String name, String manufacturer) {
        List<AircraftEngineModel> result = new ArrayList<>();
        for (AircraftEngineModel engine : findAll()) {
            if (engine.modelName().toString().equals(name) && engine.manufacturer().toString().equals(manufacturer)) {
                result.add(engine);
            }
        }
        return result;
    }
}
