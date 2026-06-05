package eapli.exemplo.aircraftmanagement.repositories;

import eapli.exemplo.aircraftmanagement.domain.AircraftModel;
import eapli.framework.domain.repositories.DomainRepository;

import java.util.Optional;

public interface AircraftModelRepository extends DomainRepository<Long, AircraftModel> {
    Optional<AircraftModel> findByModelNameAndManufacturer(String modelName, String manufacturer);
}