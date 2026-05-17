package eapli.exemplo.aircraftmanagement.application;

import eapli.exemplo.aircraftmanagement.domain.*;
import eapli.exemplo.aircraftmanagement.repositories.AircraftEngineModelRepository;
import eapli.exemplo.infrastructure.persistence.PersistenceContext;
import eapli.exemplo.usermanagement.domain.AlSafeRoles;
import eapli.framework.application.UseCaseController;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;

@UseCaseController
public class AddAircraftEngineModelController {

    private final AuthorizationService authz;
    private final AircraftEngineModelRepository repository;

    public AddAircraftEngineModelController() {
        this.authz = AuthzRegistry.authorizationService();
        this.repository = PersistenceContext.repositories().aircraftEngineModels();
    }

    public AddAircraftEngineModelController(AuthorizationService authz, AircraftEngineModelRepository repository) {
        this.authz = authz;
        this.repository = repository;
    }

    public AircraftEngineModel addAircraftEngineModel(String modelName, String manufacturer, 
                                                      EngineType type, double power, 
                                                      EngineFuelType fuelType, double efficiency) {
        
        // Ensure only Backoffice Operators can execute this task
        authz.ensureAuthenticatedUserHasAnyOf(AlSafeRoles.BACKOFFICE_OPERATOR, AlSafeRoles.POWER_USER);

        // Check if an engine model with the same name and manufacturer already exists
        Iterable<AircraftEngineModel> existing = repository.findByNameAndManufacturer(modelName, manufacturer);
        if (existing.iterator().hasNext()) {
            throw new IllegalArgumentException("An aircraft engine model with the same name and manufacturer already exists.");
        }

        AircraftEngineModel engineModel = new AircraftEngineModel(
                new EngineModelName(modelName),
                new Manufacturer(manufacturer),
                type,
                new Power(power),
                fuelType,
                new Efficiency(efficiency)
        );

        return repository.save(engineModel);
    }
}
