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
 * Uses fixed historical dates so demo data does not block manual entry for today's date.
 */
public class WeatherDataBootstrapper implements Action {

    private static final Logger LOGGER = LogManager.getLogger(WeatherDataBootstrapper.class);

    /** Demo-only dates; avoid colliding with operator registrations using today's date. */
    private static final LocalDate DEMO_DATE_1 = LocalDate.of(2025, 1, 15);
    private static final LocalDate DEMO_DATE_2 = LocalDate.of(2025, 1, 14);

    @Override
    public boolean execute() {
        final RegisterWeatherDataController controller = new RegisterWeatherDataController();
        int loaded = 0;

        for (final AirControlArea area : controller.airControlAreas()) {
            final String areaCode = area.areaCode().toString();
            try {
                controller.registerWeatherData(areaCode, DEMO_DATE_1, "DEMO_STATION_1",
                        5.0, 180.0, 10.0, PrecipitationType.NONE, 0.0, 15.0);
                controller.registerWeatherData(areaCode, DEMO_DATE_2, "DEMO_STATION_2",
                        8.0, 90.0, 8.0, PrecipitationType.RAIN, 2.5, 12.0);
                loaded++;
            } catch (final Exception e) {
                LOGGER.warn("-> Dados meteorológicos de demo para {} ignorados: {}", areaCode, e.getMessage());
            }
        }

        if (loaded == 0) {
            LOGGER.warn("-> Nenhuma Air Control Area encontrada. Dados meteorológicos de demo ignorados.");
        } else {
            LOGGER.info("-> Dados meteorológicos de demo carregados para {} área(s).", loaded);
        }
        return true;
    }
}
