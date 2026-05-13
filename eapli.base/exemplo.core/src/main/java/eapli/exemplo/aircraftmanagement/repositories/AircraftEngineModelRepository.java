package eapli.exemplo.aircraftmanagement.repositories;

import eapli.exemplo.aircraftmanagement.domain.AircraftEngineModel;
import eapli.framework.domain.repositories.DomainRepository;

public interface AircraftEngineModelRepository extends DomainRepository<Long, AircraftEngineModel> {
    
    /**
     * Tenta encontrar um motor baseado no nome e fabricante.
     * Como a combination de modelName e manufacturerName é única.
     */
    Iterable<AircraftEngineModel> findByNameAndManufacturer(String name, String manufacturer);
}
