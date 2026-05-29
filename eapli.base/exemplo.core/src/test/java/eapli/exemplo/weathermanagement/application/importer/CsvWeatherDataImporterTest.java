package eapli.exemplo.weathermanagement.application.importer;

import eapli.exemplo.weathermanagement.domain.WeatherData;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests for {@link CsvWeatherDataImporter}.
 *
 * Convention: Arrange / Act / Assert (AAA).
 */
class CsvWeatherDataImporterTest {

    /** CSV header — matches the format expected by the importer. */
    private static final String HEADER =
            "area_code,reference_date,source,wind_speed_ms,wind_direction_deg,"
            + "visibility_km,precipitation_type,precipitation_intensity_mm_h,temperature_celsius";

    /** A valid data row used as a known-good baseline across several tests. */
    private static final String VALID_ROW_EUR01 =
            "EUR01,2026-05-15,STATION_A,5.0,180.0,10.0,NONE,0.0,15.0";
    private static final String VALID_ROW_NAM02 =
            "NAM02,2026-05-16,STATION_B,8.0,90.0,8.0,RAIN,2.5,12.0";

    private final CsvWeatherDataImporter importer = new CsvWeatherDataImporter();

    // -------------------------------------------------------------------------
    // helpers
    // -------------------------------------------------------------------------

    private static InputStream stream(final String... lines) {
        final String content = String.join("\n", lines);
        return new ByteArrayInputStream(content.getBytes(StandardCharsets.UTF_8));
    }

    // -------------------------------------------------------------------------
    // tests
    // -------------------------------------------------------------------------

    @Test
    void ensureValidCsvWithMultipleLinesReturnsCorrectList() throws IOException {
        // Arrange
        final InputStream source = stream(HEADER, VALID_ROW_EUR01, VALID_ROW_NAM02);

        // Act
        final List<WeatherData> result = importer.importFrom(source);

        // Assert
        assertEquals(2, result.size());
        assertEquals("EUR01", result.get(0).areaCode().toString());
        assertEquals("NAM02", result.get(1).areaCode().toString());
    }

    @Test
    void ensureLineWithInvalidNumericValueIsSkippedAndOthersAreImported() throws IOException {
        // Arrange — wind_speed_ms is "NOT_A_NUMBER" in the first data row
        final String invalidRow = "EUR01,2026-05-15,STATION_A,NOT_A_NUMBER,180.0,10.0,NONE,0.0,15.0";
        final InputStream source = stream(HEADER, invalidRow, VALID_ROW_NAM02);

        // Act
        final List<WeatherData> result = importer.importFrom(source);

        // Assert
        assertEquals(1, result.size());
        assertEquals("NAM02", result.get(0).areaCode().toString());
    }

    @Test
    void ensureFileWithOnlyHeaderReturnsEmptyList() throws IOException {
        // Arrange
        final InputStream source = stream(HEADER);

        // Act
        final List<WeatherData> result = importer.importFrom(source);

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void ensureDateInWrongFormatIsSkipped() throws IOException {
        // Arrange — date "15-05-2026" is DD-MM-YYYY, not the expected YYYY-MM-DD
        final String badDateRow = "EUR01,15-05-2026,STATION_A,5.0,180.0,10.0,NONE,0.0,15.0";
        final InputStream source = stream(HEADER, badDateRow, VALID_ROW_NAM02);

        // Act
        final List<WeatherData> result = importer.importFrom(source);

        // Assert
        assertEquals(1, result.size());
        assertEquals("NAM02", result.get(0).areaCode().toString());
    }

    @Test
    void ensureUnknownPrecipitationTypeIsSkipped() throws IOException {
        // Arrange — "DRIZZLE" is not in PrecipitationType enum {NONE, RAIN, SNOW, HAIL}
        final String unknownPrecipRow = "EUR01,2026-05-15,STATION_A,5.0,180.0,10.0,DRIZZLE,0.0,15.0";
        final InputStream source = stream(HEADER, unknownPrecipRow, VALID_ROW_NAM02);

        // Act
        final List<WeatherData> result = importer.importFrom(source);

        // Assert
        assertEquals(1, result.size());
        assertEquals("NAM02", result.get(0).areaCode().toString());
    }

    @Test
    void ensureTemperatureOutOfRangeIsSkipped() throws IOException {
        // Arrange — 70.0 °C exceeds the domain maximum of 60 °C
        final String hotRow = "EUR01,2026-05-15,STATION_A,5.0,180.0,10.0,NONE,0.0,70.0";
        final InputStream source = stream(HEADER, hotRow, VALID_ROW_NAM02);

        // Act
        final List<WeatherData> result = importer.importFrom(source);

        // Assert
        assertEquals(1, result.size());
        assertEquals("NAM02", result.get(0).areaCode().toString());
    }
}
