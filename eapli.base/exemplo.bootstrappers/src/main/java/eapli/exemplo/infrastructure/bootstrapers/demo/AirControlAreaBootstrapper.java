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
            controller.registerAirControlArea("EUR01", Arrays.asList(
                    new Coordinates(30.0, -20.0),
                    new Coordinates(50.0, -20.0),
                    new Coordinates(50.0, 10.0),
                    new Coordinates(30.0, 10.0)
            ), 1000.0);
            
            controller.registerAirControlArea("USA01", Arrays.asList(
                    new Coordinates(24.0, -125.0),
                    new Coordinates(49.0, -125.0),
                    new Coordinates(49.0, -66.0),
                    new Coordinates(24.0, -66.0)
            ), 2000.0);

            LOGGER.info("-> Air Control Areas bootstrapped successfully.");
        } catch (Exception e) {
            LOGGER.warn("-> Air Control Areas already exist or an error occurred: {}", e.getMessage());
        }
        return true;
    }
}
