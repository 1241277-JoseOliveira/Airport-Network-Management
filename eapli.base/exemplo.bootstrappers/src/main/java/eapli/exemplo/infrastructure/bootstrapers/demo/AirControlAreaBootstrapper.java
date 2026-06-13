package eapli.exemplo.infrastructure.bootstrapers.demo;

import eapli.exemplo.aircontrolarea.application.RegisterAirControlAreaController;
import eapli.exemplo.airportmanagement.domain.Coordinates;
import eapli.framework.actions.Action;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.Arrays;

public class AirControlAreaBootstrapper implements Action {
    private static final Logger LOGGER = LogManager.getLogger(AirControlAreaBootstrapper.class);

    @Override
    public boolean execute() {
        final RegisterAirControlAreaController controller = new RegisterAirControlAreaController();

        try {
            // EUR01: Iberian Peninsula + Western France + North Africa coast
            // Bounds: lat [30, 50], lon [-20, 10]
            controller.registerAirControlArea("EUR01", Arrays.asList(
                    new Coordinates(30.0, -20.0),
                    new Coordinates(50.0, -20.0),
                    new Coordinates(50.0, 10.0),
                    new Coordinates(30.0, 10.0)
            ), 1000.0);
            LOGGER.info("-> AirControlArea 'EUR01' bootstrapped.");
        } catch (Exception e) {
            LOGGER.warn("-> AirControlArea 'EUR01' already exists or error: {}", e.getMessage());
        }

        try {
            // USA01: Continental USA
            // Bounds: lat [24, 49], lon [-125, -66]
            controller.registerAirControlArea("USA01", Arrays.asList(
                    new Coordinates(24.0, -125.0),
                    new Coordinates(49.0, -125.0),
                    new Coordinates(49.0, -66.0),
                    new Coordinates(24.0, -66.0)
            ), 2000.0);
            LOGGER.info("-> AirControlArea 'USA01' bootstrapped.");
        } catch (Exception e) {
            LOGGER.warn("-> AirControlArea 'USA01' already exists or error: {}", e.getMessage());
        }

        try {
            // EUR02: Northern/Central Europe (UK, Germany, Benelux, Scandinavia)
            // Bounds: lat [48, 58], lon [-3, 15]
            controller.registerAirControlArea("EUR02", Arrays.asList(
                    new Coordinates(48.0, -3.0),
                    new Coordinates(58.0, -3.0),
                    new Coordinates(58.0, 15.0),
                    new Coordinates(48.0, 15.0)
            ), 1500.0);
            LOGGER.info("-> AirControlArea 'EUR02' bootstrapped.");
        } catch (Exception e) {
            LOGGER.warn("-> AirControlArea 'EUR02' already exists or error: {}", e.getMessage());
        }

        return true;
    }
}
