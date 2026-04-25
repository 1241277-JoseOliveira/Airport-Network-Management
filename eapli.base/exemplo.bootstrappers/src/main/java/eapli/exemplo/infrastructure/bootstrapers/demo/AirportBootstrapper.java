package eapli.exemplo.infrastructure.bootstrapers.demo;

import eapli.exemplo.airportmanagement.application.AddAirportController;
import eapli.framework.actions.Action;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class AirportBootstrapper implements Action {
    private static final Logger LOGGER = LogManager.getLogger(AirportBootstrapper.class);

    @Override
    public boolean execute() {
        final AddAirportController controller = new AddAirportController();

        try {
            controller.addAirport("OPO", "LPPR", "Francisco Sá Carneiro", "Porto", "PT", 41.2481, -8.6813, 69.0, "EUR01");
            controller.addAirport("LIS", "LPPT", "Humberto Delgado", "Lisboa", "PT", 38.7742, -9.1342, 114.0, "EUR01");
            controller.addAirport("FAO", "LPFR", "Faro", "Faro", "PT", 37.0144, -7.9659, 7.0, "EUR01");
            LOGGER.info("-> Aeroportos de teste carregados com sucesso.");
        } catch (Exception e) {
            LOGGER.warn("-> Os aeroportos de teste já existem na Base de Dados ou ocorreu um erro: {}", e.getMessage());
        }
        return true;
    }
}