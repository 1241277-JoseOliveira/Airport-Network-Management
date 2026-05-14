package eapli.exemplo.infrastructure.bootstrapers.demo;

import eapli.exemplo.airportmanagement.application.AddAirportController;
import eapli.framework.actions.Action;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import eapli.exemplo.aircontrolarea.domain.AirControlArea;
import eapli.exemplo.aircontrolarea.domain.AreaCode;
import eapli.exemplo.airportmanagement.domain.Coordinates;
import eapli.exemplo.aircontrolarea.application.RegisterAirControlAreaController;
import java.util.Arrays;
import java.util.Iterator;

public class AirportBootstrapper implements Action {
    private static final Logger LOGGER = LogManager.getLogger(AirportBootstrapper.class);

    @Override
    public boolean execute() {
        final AddAirportController controller = new AddAirportController();

        try {
            Iterator<AirControlArea> it = controller.airControlAreas().iterator();
            if (!it.hasNext()) {
                LOGGER.info("-> Nenhuma AirControlArea encontrada. A criar 'EUR01' por defeito.");
                RegisterAirControlAreaController areaController = new RegisterAirControlAreaController();
                areaController.registerAirControlArea("EUR01", Arrays.asList(
                        new Coordinates(30.0, -20.0),
                        new Coordinates(50.0, -20.0),
                        new Coordinates(50.0, 10.0),
                        new Coordinates(30.0, 10.0)
                ), 1000.0);
                it = controller.airControlAreas().iterator();
            }
            AirControlArea eur01 = null;
            while(it.hasNext()) {
                AirControlArea current = it.next();
                if(current.areaCode().equals(new AreaCode("EUR01"))) {
                    eur01 = current;
                    break;
                }
            }
            if (eur01 == null) eur01 = controller.airControlAreas().iterator().next();

            controller.addAirport("OPO", "LPPR", "Francisco Sá Carneiro", "Porto", "PT", 41.2481, -8.6813, 69.0, eur01);
            controller.addAirport("LIS", "LPPT", "Humberto Delgado", "Lisboa", "PT", 38.7742, -9.1342, 114.0, eur01);
            controller.addAirport("FAO", "LPFR", "Faro", "Faro", "PT", 37.0144, -7.9659, 7.0, eur01);
            LOGGER.info("-> Aeroportos de teste carregados com sucesso.");
        } catch (Exception e) {
            LOGGER.warn("-> Os aeroportos de teste já existem na Base de Dados ou ocorreu um erro: {}", e.getMessage());
        }
        return true;
    }
}