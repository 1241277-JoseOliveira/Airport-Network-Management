package eapli.exemplo.infrastructure.bootstrapers.demo;

import eapli.exemplo.aircraftmanagement.application.AddAircraftEngineModelController;
import eapli.exemplo.aircraftmanagement.domain.EngineFuelType;
import eapli.exemplo.aircraftmanagement.domain.EngineType;
import eapli.framework.actions.Action;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class EngineModelBootstrapper implements Action {
    private static final Logger LOGGER = LoggerFactory.getLogger(EngineModelBootstrapper.class);

    @Override
    public boolean execute() {
        final AddAircraftEngineModelController controller = new AddAircraftEngineModelController();

        registerEngine(controller, "CFM56-5B", "CFM International", EngineType.TURBOFAN, 120.0, EngineFuelType.JET_A1, 0.35);
        registerEngine(controller, "GE90-115B", "General Electric", EngineType.TURBOFAN, 510.0, EngineFuelType.JET_A1, 0.40);
        registerEngine(controller, "Trent 700", "Rolls-Royce", EngineType.TURBOFAN, 311.0, EngineFuelType.JET_A1, 0.38);
        registerEngine(controller, "PW4000", "Pratt & Whitney", EngineType.TURBOFAN, 280.0, EngineFuelType.JET_A1, 0.36);

        return true;
    }

    private void registerEngine(final AddAircraftEngineModelController controller,
                                 final String name, final String manufacturer,
                                 final EngineType type, final double power,
                                 final EngineFuelType fuelType, final double efficiency) {
        try {
            controller.addAircraftEngineModel(name, manufacturer, type, power, fuelType, efficiency);
            LOGGER.info("-> Engine '{}' registered.", name);
        } catch (final Exception e) {
            LOGGER.warn("-> Engine '{}' already exists or error: {}", name, e.getMessage());
        }
    }
}
