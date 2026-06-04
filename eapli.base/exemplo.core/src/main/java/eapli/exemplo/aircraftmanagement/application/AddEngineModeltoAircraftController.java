package eapli.exemplo.aircraftmanagement.application;

import eapli.exemplo.aircraftmanagement.domain.AircraftEngineModel;
import eapli.exemplo.aircraftmanagement.domain.AircraftModel;
import eapli.exemplo.aircraftmanagement.repositories.AircraftEngineModelRepository;
import eapli.exemplo.aircraftmanagement.repositories.AircraftModelRepository;
import eapli.exemplo.infrastructure.persistence.PersistenceContext;
import eapli.exemplo.usermanagement.domain.ExemploRoles;
import eapli.framework.application.UseCaseController;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;

@UseCaseController
public class AddEngineModeltoAircraftController {

    private final AuthorizationService authz;
    private final AircraftModelRepository aircraftModelRepository;
    private final AircraftEngineModelRepository engineModelRepository;

    public AddEngineModeltoAircraftController() {
        this.authz = AuthzRegistry.authorizationService();
        this.aircraftModelRepository = PersistenceContext.repositories().aircraftModels();
        this.engineModelRepository = PersistenceContext.repositories().aircraftEngineModels();
    }

    public AddEngineModeltoAircraftController(final AuthorizationService authz,
                                              final AircraftModelRepository aircraftModelRepository,
                                              final AircraftEngineModelRepository engineModelRepository) {
        this.authz = authz;
        this.aircraftModelRepository = aircraftModelRepository;
        this.engineModelRepository = engineModelRepository;
    }

    public Iterable<AircraftModel> aircraftModels() {
        authz.ensureAuthenticatedUserHasAnyOf(ExemploRoles.BACKOFFICE_OPERATOR, ExemploRoles.ADMIN);
        return aircraftModelRepository.findAll();
    }

    public Iterable<AircraftEngineModel> engineModels() {
        authz.ensureAuthenticatedUserHasAnyOf(ExemploRoles.BACKOFFICE_OPERATOR, ExemploRoles.ADMIN);
        return engineModelRepository.findAll();
    }

    /**
     * Associates an existing engine model with an aircraft model (certification).
     *
     * @param aircraftModelId database id of the {@link AircraftModel}
     * @param engineModelId   database id of the {@link AircraftEngineModel}
     */
    public AircraftModel addEngineModelToAircraft(final String aircraftModelId, final String engineModelId) {
        authz.ensureAuthenticatedUserHasAnyOf(ExemploRoles.BACKOFFICE_OPERATOR, ExemploRoles.ADMIN);

        final Long modelId = parseId(aircraftModelId, "Aircraft Model");
        final Long engineId = parseId(engineModelId, "Engine Model");

        final AircraftModel aircraftModel = aircraftModelRepository.ofIdentity(modelId)
                .orElseThrow(() -> new IllegalArgumentException("Aircraft Model not found with ID: " + modelId));

        final AircraftEngineModel engineModel = engineModelRepository.ofIdentity(engineId)
                .orElseThrow(() -> new IllegalArgumentException("Engine Model not found with ID: " + engineId));

        final String engineName = engineModel.modelName().toString();
        aircraftModel.certifyEngine(engineName);

        return aircraftModelRepository.save(aircraftModel);
    }

    private static Long parseId(final String idText, final String label) {
        if (idText == null || idText.trim().isEmpty()) {
            throw new IllegalArgumentException(label + " ID cannot be empty.");
        }
        try {
            return Long.parseLong(idText.trim());
        } catch (final NumberFormatException e) {
            throw new IllegalArgumentException(label + " ID must be a numeric database id.");
        }
    }
}
