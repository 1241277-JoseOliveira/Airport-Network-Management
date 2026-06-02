package eapli.exemplo.aircraftmanagement.application;

import eapli.exemplo.aircraftmanagement.domain.Aircraft;
import eapli.exemplo.aircraftmanagement.domain.AircraftModel;
import eapli.exemplo.aircraftmanagement.domain.EngineModelName;
import eapli.exemplo.aircraftmanagement.repositories.AircraftModelRepository;
import eapli.exemplo.aircraftmanagement.repositories.AircraftRepository;
import eapli.exemplo.infrastructure.persistence.PersistenceContext;
import eapli.exemplo.usermanagement.domain.AlSafeRoles;
import eapli.framework.application.UseCaseController;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;

import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@UseCaseController
public class RemoveEngineModelController {

    private final AuthorizationService authz;
    private final AircraftRepository aircraftRepo;
    private final AircraftModelRepository modelRepo;

    public RemoveEngineModelController() {
        this.authz = AuthzRegistry.authorizationService();
        this.aircraftRepo = PersistenceContext.repositories().aircrafts();
        this.modelRepo = PersistenceContext.repositories().aircraftModels();
    }

    public RemoveEngineModelController(AuthorizationService authz, AircraftRepository aircraftRepo,
                                 AircraftModelRepository modelRepo) {
        this.authz = authz;
        this.aircraftRepo = aircraftRepo;
        this.modelRepo = modelRepo;
    }

    public Map.Entry<String, Boolean> RemoveEngineModel(String engineModel, Long aircraftModel)
    {
        authz.ensureAuthenticatedUserHasAnyOf(AlSafeRoles.BACKOFFICE_OPERATOR);

        AircraftModel model = modelRepo.ofIdentity(aircraftModel)
                .orElseThrow(() -> new IllegalArgumentException("Aircraft Model not found with ID: " + aircraftModel));

        if(model.certifiedEngines().size() < 2)
            return new AbstractMap.SimpleEntry<>("The model needs to have at least 2 certified engine models for one to be removed", false);

        final EngineModelName engine = new EngineModelName(engineModel);
        if (!model.isEngineCertified(engine)) {
            return new AbstractMap.SimpleEntry<>("The engine '" + engineModel + "' is not certified for this model. Certified engines are: " + model.certifiedEngines(), false);
        }

        Iterable<Aircraft> aircrafts = aircraftRepo.findAll();
        List<Aircraft> allAircrafts = new ArrayList<>();
        aircrafts.forEach(allAircrafts::add);

        for(Aircraft aircraft : allAircrafts)
        {
            if(aircraft.getActiveEngine() != null && aircraft.getActiveEngine().toString().equalsIgnoreCase(engineModel))
                return new AbstractMap.SimpleEntry<>("The engine '" + engineModel + "' cannot be removed because it is used in aircraft!", false);
        }

        try {
            model.decertifyEngine(engine);
            modelRepo.save(model);
        } catch (Exception e) {
            return new AbstractMap.SimpleEntry<>(e.getMessage(), false);
        }

        return new AbstractMap.SimpleEntry<>("Engine Model removed successfully!", true);
    }
}
