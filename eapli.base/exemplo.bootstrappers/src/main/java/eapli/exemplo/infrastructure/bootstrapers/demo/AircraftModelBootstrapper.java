package eapli.exemplo.infrastructure.bootstrapers.demo;

import eapli.exemplo.aircraftmanagement.application.CreateAircraftModelController;
import eapli.exemplo.aircraftmanagement.domain.AircraftType;
import eapli.framework.actions.Action;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashSet;
import java.util.Set;

public class AircraftModelBootstrapper implements Action {
    private static final Logger LOGGER = LoggerFactory.getLogger(AircraftModelBootstrapper.class);

    @Override
    public boolean execute() {
        final CreateAircraftModelController controller = new CreateAircraftModelController();

        registerModel(controller, "A320-200", "Airbus", AircraftType.PASSENGER, "TURBOFAN",
                42600.0, 78000.0, 24210.0, 12000.0, 828.0, 122.6, 0.02, 0.4, "CFM56-5B", 180);

        registerModel(controller, "777-300ER", "Boeing", AircraftType.PASSENGER, "TURBOFAN",
                167800.0, 351500.0, 181280.0, 13100.0, 905.0, 427.8, 0.015, 0.35, "GE90-115B", 396);

        registerModel(controller, "A330-300", "Airbus", AircraftType.PASSENGER, "TURBOFAN",
                124500.0, 242000.0, 97530.0, 12500.0, 871.0, 361.6, 0.018, 0.38, "Trent 700", 300);

        return true;
    }

    private void registerModel(final CreateAircraftModelController controller,
                                final String name, final String manufacturer,
                                final AircraftType type, final String motorization,
                                final double emptyWeight, final double mtow,
                                final double maxFuel, final double ceiling,
                                final double speed, final double wingArea,
                                final double cd, final double cl,
                                final String engineName, final int maxPassengerCapacity) {
        try {
            Set<String> engines = new HashSet<>();
            engines.add(engineName);
            controller.createAircraftModel(name, manufacturer, type, motorization,
                    emptyWeight, mtow, maxFuel, ceiling, speed, wingArea, cd, cl, engines, maxPassengerCapacity);
            LOGGER.info("-> Aircraft Model '{}' registered.", name);
        } catch (final Exception e) {
            LOGGER.warn("-> Aircraft Model '{}' already exists or error: {}", name, e.getMessage());
        }
    }
}
