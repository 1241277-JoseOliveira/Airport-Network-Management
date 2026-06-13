package eapli.exemplo.infrastructure.bootstrapers.demo;

import eapli.exemplo.aircontrolarea.domain.AirControlArea;
import eapli.exemplo.weathermanagement.application.RegisterWeatherDataController;
import eapli.exemplo.weathermanagement.domain.PrecipitationType;
import eapli.framework.actions.Action;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.time.LocalDate;

/**
 * Bootstrapper for demo weather data.
 * Uses fixed historical dates to avoid colliding with manual operator entries.
 * windSpeed is in m/s (NOT knots).
 * Unique constraint: (area_code, reference_date, source).
 */
public class WeatherDataBootstrapper implements Action {

    private static final Logger LOGGER = LogManager.getLogger(WeatherDataBootstrapper.class);

    // Original demo dates (Jan 2025)
    private static final LocalDate DEMO_DATE_1 = LocalDate.of(2025, 1, 15);
    private static final LocalDate DEMO_DATE_2 = LocalDate.of(2025, 1, 14);

    // Aligned with FlightPlan demo dates (Dec 2025)
    private static final LocalDate DEC_01 = LocalDate.of(2025, 12, 1);
    private static final LocalDate DEC_02 = LocalDate.of(2025, 12, 2);
    private static final LocalDate DEC_03 = LocalDate.of(2025, 12, 3);
    private static final LocalDate DEC_04 = LocalDate.of(2025, 12, 4);
    private static final LocalDate DEC_05 = LocalDate.of(2025, 12, 5);
    private static final LocalDate DEC_06 = LocalDate.of(2025, 12, 6);

    @Override
    public boolean execute() {
        final RegisterWeatherDataController controller = new RegisterWeatherDataController();
        int loaded = 0;

        for (final AirControlArea area : controller.airControlAreas()) {
            final String areaCode = area.areaCode().toString();

            switch (areaCode) {
                case "EUR01" -> {
                    // Original demo data (Jan 2025)
                    loaded += reg(controller, areaCode, DEMO_DATE_1, "DEMO_STATION_1",
                            5.0, 180.0, 10.0, PrecipitationType.NONE, 0.0, 15.0);
                    loaded += reg(controller, areaCode, DEMO_DATE_2, "DEMO_STATION_2",
                            8.0,  90.0,  8.0, PrecipitationType.RAIN, 2.5, 12.0);
                    // Dec 2025 — one record per day, unique source per day
                    loaded += reg(controller, areaCode, DEC_01, "DEMO_DEC01",
                             7.5, 270.0, 10.0, PrecipitationType.NONE, 0.0,  8.0);
                    loaded += reg(controller, areaCode, DEC_02, "DEMO_DEC02",
                             4.0, 180.0,  8.0, PrecipitationType.RAIN, 1.5,  6.0);
                    loaded += reg(controller, areaCode, DEC_03, "DEMO_DEC03",
                            12.0, 260.0,  5.0, PrecipitationType.NONE, 0.0,  4.0);
                    loaded += reg(controller, areaCode, DEC_04, "DEMO_DEC04",
                             6.0,  90.0, 12.0, PrecipitationType.NONE, 0.0, 10.0);
                    loaded += reg(controller, areaCode, DEC_05, "DEMO_DEC05",
                             5.0,   0.0, 15.0, PrecipitationType.NONE, 0.0,  7.0);
                    loaded += reg(controller, areaCode, DEC_06, "DEMO_DEC06",
                             3.0, 270.0, 10.0, PrecipitationType.NONE, 0.0,  9.0);
                }
                case "EUR02" -> {
                    // Dec 2025 for routes through Northern Europe
                    loaded += reg(controller, areaCode, DEC_03, "DEMO_DEC03",
                            10.0, 270.0, 12.0, PrecipitationType.NONE, 0.0,  2.0);
                    loaded += reg(controller, areaCode, DEC_05, "DEMO_DEC05",
                             8.0, 230.0, 10.0, PrecipitationType.NONE, 0.0,  5.0);
                }
                case "USA01" -> {
                    // Original demo data (Jan 2025)
                    loaded += reg(controller, areaCode, DEMO_DATE_1, "DEMO_STATION_1",
                            5.0, 180.0, 10.0, PrecipitationType.NONE, 0.0, 15.0);
                    loaded += reg(controller, areaCode, DEMO_DATE_2, "DEMO_STATION_2",
                            8.0,  90.0,  8.0, PrecipitationType.RAIN, 2.5, 12.0);
                }
                default -> LOGGER.debug("-> No weather demo data for area: {}", areaCode);
            }
        }

        LOGGER.info("-> Weather data bootstrapped: {} new records.", loaded);
        return true;
    }

    /** Registers one WeatherData record, ignoring errors (already exists). Returns 1 on success, 0 on failure. */
    private int reg(RegisterWeatherDataController ctrl, String areaCode, LocalDate date, String source,
                    double windSpeedMs, double windDirDeg, double visKm,
                    PrecipitationType precip, double precipIntensity, double tempC) {
        try {
            ctrl.registerWeatherData(areaCode, date, source, windSpeedMs, windDirDeg,
                    visKm, precip, precipIntensity, tempC);
            LOGGER.info("-> Weather [{}] {} ({}) registered.", areaCode, date, source);
            return 1;
        } catch (Exception e) {
            LOGGER.warn("-> Weather [{}] {} ({}) skipped: {}", areaCode, date, source, e.getMessage());
            return 0;
        }
    }
}
