package eapli.exemplo.aircraftmanagement.application;

import eapli.exemplo.aircraftmanagement.domain.AircraftEngineModel;
import eapli.exemplo.aircraftmanagement.domain.AircraftModel;
import eapli.exemplo.aircraftmanagement.domain.AircraftType;
import eapli.exemplo.aircraftmanagement.repositories.AircraftModelRepository;
import eapli.exemplo.infrastructure.persistence.PersistenceContext;
import eapli.exemplo.usermanagement.domain.AlSafeRoles;
import eapli.exemplo.usermanagement.domain.ExemploRoles;
import eapli.framework.application.UseCaseController;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;

import java.util.Set;
import java.util.TreeSet;

@UseCaseController
public class CreateAircraftModelController {

    private final AuthorizationService authz = AuthzRegistry.authorizationService();
    private final AircraftModelRepository repository = PersistenceContext.repositories().aircraftModels();

    public Iterable<AircraftEngineModel> getAvailableEngineModels() {
        authz.ensureAuthenticatedUserHasAnyOf(ExemploRoles.BACKOFFICE_OPERATOR, ExemploRoles.ADMIN, AlSafeRoles.POWER_USER);
        return PersistenceContext.repositories().aircraftEngineModels().findAll();
    }

    public Set<String> getAvailableManufacturers() {
        authz.ensureAuthenticatedUserHasAnyOf(ExemploRoles.BACKOFFICE_OPERATOR, ExemploRoles.ADMIN, AlSafeRoles.POWER_USER);
        Set<String> manufacturers = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        for (AircraftModel am : repository.findAll()) {
            manufacturers.add(am.manufacturer());
        }
        for (AircraftEngineModel em : PersistenceContext.repositories().aircraftEngineModels().findAll()) {
            manufacturers.add(em.manufacturer().toString());
        }
        return manufacturers;
    }

    public AircraftModel createAircraftModel(String modelName, String manufacturer, AircraftType type,
                                             String motorization, double emptyWeight, double mtow,
                                             double maxFuel, double ceiling, double speed, double wingArea,
                                             double cd, double cl, Set<String> engines, int maxPassengerCapacity) {

        // Garante que só o Backoffice Operator (ou Admin) pode fazer isto[cite: 1]
        authz.ensureAuthenticatedUserHasAnyOf(ExemploRoles.BACKOFFICE_OPERATOR, ExemploRoles.ADMIN, AlSafeRoles.POWER_USER);

        if ((type == AircraftType.PASSENGER || type == AircraftType.MIXED) && maxPassengerCapacity <= 0) {
            throw new IllegalArgumentException(
                    "Maximum passenger capacity is required for passenger and mixed aircraft models.");
        }

        if (repository.findByModelNameAndManufacturer(modelName, manufacturer).isPresent()) {
            throw new IllegalArgumentException("An aircraft model with the name '" + modelName + "' and manufacturer '" + manufacturer + "' already exists.");
        }

        AircraftModel newModel = new AircraftModel(modelName, manufacturer, type, motorization,
                emptyWeight, mtow, maxFuel, ceiling, speed,
                wingArea, cd, cl, engines, maxPassengerCapacity);

        return repository.save(newModel);
    }
}