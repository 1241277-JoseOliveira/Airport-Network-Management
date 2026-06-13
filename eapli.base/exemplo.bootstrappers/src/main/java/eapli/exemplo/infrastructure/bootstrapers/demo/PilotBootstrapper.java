package eapli.exemplo.infrastructure.bootstrapers.demo;

import eapli.exemplo.aircraftmanagement.domain.AircraftModel;
import eapli.exemplo.aircraftmanagement.repositories.AircraftModelRepository;
import eapli.exemplo.companymanagement.domain.IataCode;
import eapli.exemplo.infrastructure.persistence.PersistenceContext;
import eapli.exemplo.pilotmanagement.domain.Pilot;
import eapli.exemplo.pilotmanagement.repositories.PilotRepository;
import eapli.framework.actions.Action;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Set;

/**
 * Bootstrapper for Pilot domain entities.
 * NOTE: SystemUsers with PILOT role are created by BackofficeUsersBootstrapper.
 * This class creates the Pilot aggregate (company + certified models).
 * MUST run AFTER AircraftModelBootstrapper and AirTransportCompanyBootstrapper.
 */
public class PilotBootstrapper implements Action {
    private static final Logger LOGGER = LoggerFactory.getLogger(PilotBootstrapper.class);

    @Override
    public boolean execute() {
        final AircraftModelRepository modelRepo = PersistenceContext.repositories().aircraftModels();
        final PilotRepository         pilotRepo = PersistenceContext.repositories().pilots();

        // Resolve model IDs dynamically (AUTO_GENERATED — never hardcode!)
        Long idA320 = null, idA330 = null, id777 = null;
        for (AircraftModel m : modelRepo.findAll()) {
            switch (m.modelName()) {
                case "A320-200"  -> idA320 = m.identity();
                case "A330-300"  -> idA330 = m.identity();
                case "B777-300" -> id777  = m.identity();
            }
        }

        if (idA320 == null || idA330 == null || id777 == null) {
            LOGGER.warn("-> Aircraft models not found. Skipping PilotBootstrapper. (A320={}, A330={}, 777={})",
                    idA320, idA330, id777);
            return false;
        }

        // pilot1 — TAP Air Portugal (TP), certified A320-200 + A330-300
        createPilot(pilotRepo, "pilot1", new IataCode("TP"), Set.of(idA320, idA330));

        // pilot2 — Lufthansa (LH), certified B777-300 + A320-200
        createPilot(pilotRepo, "pilot2", new IataCode("LH"), Set.of(id777, idA320));

        // pilot3 — British Airways (BA), certified A320-200
        createPilot(pilotRepo, "pilot3", new IataCode("BA"), Set.of(idA320));

        return true;
    }

    private void createPilot(final PilotRepository repo,
                              final String username,
                              final IataCode iata,
                              final Set<Long> modelIds) {
        try {
            if (repo.findByUsername(username).isEmpty()) {
                repo.save(new Pilot(username, iata, modelIds));
                LOGGER.info("-> Pilot '{}' bootstrapped (company={}, models={}).",
                        username, iata, modelIds.size());
            } else {
                LOGGER.info("-> Pilot '{}' already exists, skipping.", username);
            }
        } catch (Exception e) {
            LOGGER.warn("-> Error creating Pilot '{}': {}", username, e.getMessage());
        }
    }
}
