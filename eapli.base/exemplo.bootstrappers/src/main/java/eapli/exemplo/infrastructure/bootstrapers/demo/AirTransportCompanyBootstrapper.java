package eapli.exemplo.infrastructure.bootstrapers.demo;

import eapli.exemplo.companymanagement.application.RegisterAirTransportCompanyController;
import eapli.framework.actions.Action;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class AirTransportCompanyBootstrapper implements Action {
    private static final Logger LOGGER = LoggerFactory.getLogger(AirTransportCompanyBootstrapper.class);

    @Override
    public boolean execute() {
        final RegisterAirTransportCompanyController controller = new RegisterAirTransportCompanyController();

        registerCompany(controller, "TAP Air Portugal", "TP", "TAP");
        registerCompany(controller, "Lufthansa", "LH", "DLH");
        registerCompany(controller, "British Airways", "BA", "BAW");
        registerCompany(controller, "Air France", "AF", "AFR");
        registerCompany(controller, "Air Europa", "UX", "AEA");
        registerCompany(controller, "Ryanair", "FR", "RYR");
        return true;
    }

    private void registerCompany(final RegisterAirTransportCompanyController controller,
                                  final String name, final String iata, final String icao) {
        try {
            controller.registerCompany(name, iata, icao);
            LOGGER.info("-> Company '{}' ({}) registered.", name, iata);
        } catch (final Exception e) {
            LOGGER.warn("-> Company '{}' already exists or error: {}", name, e.getMessage());
        }
    }
}
