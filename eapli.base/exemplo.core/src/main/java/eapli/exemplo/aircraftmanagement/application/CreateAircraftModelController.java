package eapli.exemplo.aircraftmanagement.application;

import eapli.exemplo.aircraftmanagement.domain.*;
import eapli.exemplo.aircraftmanagement.repositories.AircraftModelRepository;
import eapli.exemplo.infrastructure.persistence.PersistenceContext;
import eapli.exemplo.usermanagement.domain.AlSafeRoles;
import eapli.exemplo.usermanagement.domain.ExemploRoles;
import eapli.framework.application.UseCaseController;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;

import java.util.HashSet;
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
            if (am.manufacturer() != null) {
                manufacturers.add(am.manufacturer().toString());
            }
        }
        for (AircraftEngineModel em : PersistenceContext.repositories().aircraftEngineModels().findAll()) {
            if (em.manufacturer() != null) {
                manufacturers.add(em.manufacturer().toString());
            }
        }
        return manufacturers;
    }

    public boolean aircraftModelExists(final String modelName, final String manufacturer) {
        authz.ensureAuthenticatedUserHasAnyOf(ExemploRoles.BACKOFFICE_OPERATOR, ExemploRoles.ADMIN, AlSafeRoles.POWER_USER);
        try {
            final AircraftModelName name = new AircraftModelName(modelName);
            final Manufacturer manuf = new Manufacturer(manufacturer);
            for (AircraftModel am : repository.findAll()) {
                if (am.modelName().equals(name) && am.manufacturer().equals(manuf)) {
                    return true;
                }
            }
        } catch (Exception e) {
            // Invalid formatting or other errors can default to false and let regular validation handle it
        }
        return false;
    }

    public AircraftModel createAircraftModel(String modelName, String manufacturer, AircraftType type,
                                             String motorization, double emptyWeight, double mtow,
                                             double maxFuel, double ceiling, double speed, double wingArea,
                                             double cd, double cl, Set<String> engines, int maxPassengerCapacity) {

        // Garante que só o Backoffice Operator (ou Admin) pode fazer isto
        authz.ensureAuthenticatedUserHasAnyOf(ExemploRoles.BACKOFFICE_OPERATOR, ExemploRoles.ADMIN, AlSafeRoles.POWER_USER);

        final AircraftModelName name = new AircraftModelName(modelName);
        final Manufacturer manuf = new Manufacturer(manufacturer);

        // Validar unicidade de Nome + Fabricante
        for (AircraftModel am : repository.findAll()) {
            if (am.modelName().equals(name) && am.manufacturer().equals(manuf)) {
                throw new IllegalArgumentException("Já existe um modelo de avião com o nome '" + modelName + "' e fabricante '" + manufacturer + "' registado no sistema.");
            }
        }

        final EngineType motor = EngineType.valueOf(motorization.trim().toUpperCase());

        final Set<EngineModelName> certifiedEnginesList = new HashSet<>();
        final Iterable<AircraftEngineModel> allEngines = PersistenceContext.repositories().aircraftEngineModels().findAll();
        for (String engineStr : engines) {
            AircraftEngineModel foundEngine = null;
            for (AircraftEngineModel aem : allEngines) {
                if (aem.modelName().toString().equalsIgnoreCase(engineStr.trim())) {
                    foundEngine = aem;
                    break;
                }
            }
            if (foundEngine == null) {
                throw new IllegalArgumentException("O modelo de motor '" + engineStr + "' não foi encontrado no sistema.");
            }
            if (foundEngine.type() != motor) {
                throw new IllegalArgumentException("O motor '" + engineStr + "' é do tipo " + foundEngine.type() + ", mas a motorização do avião é " + motor + ".");
            }
            certifiedEnginesList.add(foundEngine.modelName());
        }

        final EmptyWeight emptyW = new EmptyWeight(emptyWeight);
        final MaxTakeOffWeight maxT = new MaxTakeOffWeight(mtow);
        final MaxFuelCapacity maxF = new MaxFuelCapacity(maxFuel);
        final ServiceCeiling servC = new ServiceCeiling(ceiling);
        final CruiseSpeed cruiseS = new CruiseSpeed(speed);
        final WingArea wingA = new WingArea(wingArea);
        final DragCoefficient dragC = new DragCoefficient(cd);
        final LiftCoefficient liftC = new LiftCoefficient(cl);
        final MaxPassengerCapacity maxPassengerC = new MaxPassengerCapacity(maxPassengerCapacity);

        AircraftModel newModel = new AircraftModel(name, manuf, type, motor,
                emptyW, maxT, maxF, servC, cruiseS,
                wingA, dragC, liftC, certifiedEnginesList, maxPassengerC);

        return repository.save(newModel);
    }
}