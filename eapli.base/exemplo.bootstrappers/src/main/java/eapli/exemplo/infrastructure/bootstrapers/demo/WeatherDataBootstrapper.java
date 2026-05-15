package eapli.exemplo.infrastructure.bootstrapers.demo;

import eapli.exemplo.aircontrolarea.domain.AirControlArea;
import eapli.exemplo.weathermanagement.application.RegisterWeatherDataController;
import eapli.exemplo.weathermanagement.domain.PrecipitationType;
import eapli.framework.actions.Action;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.time.LocalDate;

/**
 * Bootstrapper for demo weather data in the AlSafe system.
 */
public class WeatherDataBootstrapper implements Action {

    private static final Logger LOGGER = LogManager.getLogger(WeatherDataBootstrapper.class);

    @Override
    public boolean execute() {
        final RegisterWeatherDataController controller = new RegisterWeatherDataController();

        try {
            final var areas = controller.airControlAreas().iterator();
            if (!areas.hasNext()) {
                LOGGER.warn("-> Nenhuma Air Control Area encontrada. Dados meteorológicos de demo ignorados.");
                return true;
            }

            final AirControlArea area = areas.next();
            final String areaCode = area.areaCode().toString();
            final LocalDate today = LocalDate.now();

            controller.registerWeatherData(areaCode, today, "Station1",
                    5.0, 180.0, 10.0, PrecipitationType.NONE, 0.0, 15.0);
            controller.registerWeatherData(areaCode, today.minusDays(1), "Station2",
                    8.0, 90.0, 8.0, PrecipitationType.RAIN, 2.5, 12.0);

            LOGGER.info("-> Dados meteorológicos de demo carregados com sucesso para a área {}.", areaCode);
        } catch (final Exception e) {
            LOGGER.warn("-> Os dados meteorológicos de demo já existem ou ocorreu um erro: {}", e.getMessage());
        }
        return true;
    }
}
