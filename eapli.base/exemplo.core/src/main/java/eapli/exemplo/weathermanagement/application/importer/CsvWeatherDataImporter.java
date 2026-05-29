package eapli.exemplo.weathermanagement.application.importer;

import eapli.exemplo.aircontrolarea.domain.AreaCode;
import eapli.exemplo.weathermanagement.domain.AreaWeatherCondition;
import eapli.exemplo.weathermanagement.domain.Precipitation;
import eapli.exemplo.weathermanagement.domain.PrecipitationType;
import eapli.exemplo.weathermanagement.domain.Temperature;
import eapli.exemplo.weathermanagement.domain.Visibility;
import eapli.exemplo.weathermanagement.domain.WeatherData;
import eapli.exemplo.weathermanagement.domain.WindCondition;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * CSV implementation of {@link WeatherDataImporter}.
 *
 * <p>Expected header (first line, always skipped):
 * <pre>
 * area_code,reference_date,source,wind_speed_ms,wind_direction_deg,
 * visibility_km,precipitation_type,precipitation_intensity_mm_h,temperature_celsius
 * </pre>
 *
 * <p>Invalid lines (wrong field count, unparseable numbers, invalid date,
 * unknown precipitation type, or values that violate domain invariants)
 * are silently skipped and logged at WARN level; they do not abort the import.
 */
public class CsvWeatherDataImporter implements WeatherDataImporter {

    private static final Logger LOGGER = LogManager.getLogger(CsvWeatherDataImporter.class);
    private static final int EXPECTED_FIELDS = 9;

    @Override
    public String supportedFormat() {
        return "CSV";
    }

    @Override
    public List<WeatherData> importFrom(final InputStream source) throws IOException {
        final List<WeatherData> result = new ArrayList<>();

        try (final BufferedReader reader = new BufferedReader(new InputStreamReader(source))) {
            // first line is always the header — discard it
            if (reader.readLine() == null) {
                return result;
            }

            String line;
            while ((line = reader.readLine()) != null) {
                final String trimmed = line.trim();
                if (trimmed.isEmpty()) {
                    continue;
                }
                try {
                    result.add(parseLine(trimmed));
                } catch (final Exception e) {
                    LOGGER.warn("Skipping invalid CSV line [{}]: {}", trimmed, e.getMessage());
                }
            }
        }

        return result;
    }

    // -------------------------------------------------------------------------
    // private helpers
    // -------------------------------------------------------------------------

    private static WeatherData parseLine(final String line) {
        final String[] parts = line.split(",", -1);
        if (parts.length != EXPECTED_FIELDS) {
            throw new IllegalArgumentException(
                    "Expected " + EXPECTED_FIELDS + " fields, got " + parts.length);
        }

        final String areaCodeValue    = parts[0].trim();
        final LocalDate referenceDate = LocalDate.parse(parts[1].trim());
        final String source           = parts[2].trim();
        final double windSpeedMs      = Double.parseDouble(parts[3].trim());
        final double windDirectionDeg = Double.parseDouble(parts[4].trim());
        final double visibilityKm     = Double.parseDouble(parts[5].trim());
        final PrecipitationType precipType =
                PrecipitationType.valueOf(parts[6].trim().toUpperCase());
        final double precipIntensity  = Double.parseDouble(parts[7].trim());
        final double temperatureCelsius = Double.parseDouble(parts[8].trim());

        final AreaWeatherCondition condition = new AreaWeatherCondition(
                new WindCondition(windSpeedMs, windDirectionDeg),
                new Visibility(visibilityKm),
                new Precipitation(precipType, precipIntensity),
                new Temperature(temperatureCelsius));

        return new WeatherData(
                new AreaCode(areaCodeValue),
                referenceDate,
                source,
                List.of(condition));
    }
}
