package eapli.exemplo.weathermanagement.application;

import eapli.exemplo.usermanagement.domain.AlSafeRoles;
import eapli.exemplo.weathermanagement.application.importer.WeatherDataImporter;
import eapli.exemplo.weathermanagement.domain.WeatherData;
import eapli.exemplo.weathermanagement.domain.WeatherDataRegistrationService;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link ImportBulkWeatherDataController}.
 *
 * Convention: Arrange / Act / Assert (AAA).
 */
@ExtendWith(MockitoExtension.class)
class ImportBulkWeatherDataControllerTest {

    @Mock
    private AuthorizationService authz;

    @Mock
    private WeatherDataRegistrationService registrationService;

    /** Stub importer that reports format "CSV" and returns a configurable list. */
    private WeatherDataImporter csvImporter;

    private ImportBulkWeatherDataController controller;

    @BeforeEach
    void setUp() {
        csvImporter = mock(WeatherDataImporter.class);
        when(csvImporter.supportedFormat()).thenReturn("CSV");

        controller = new ImportBulkWeatherDataController(
                authz,
                registrationService,
                List.of(csvImporter));
    }

    // -------------------------------------------------------------------------

    @Test
    void ensureImportChecksAuthorization() throws IOException {
        // Arrange
        when(csvImporter.importFrom(any(InputStream.class))).thenReturn(List.of());
        final String tmpFile = createTempCsvFile();

        // Act
        controller.importFromFile(tmpFile, "CSV");

        // Assert — authz is called with the three permitted roles
        verify(authz).ensureAuthenticatedUserHasAnyOf(
                AlSafeRoles.WEATHER_PERSON,
                AlSafeRoles.BACKOFFICE_OPERATOR,
                AlSafeRoles.POWER_USER);
    }

    @Test
    void ensureUnsupportedFormatThrowsIllegalArgumentException() {
        // Arrange — "JSON" is not registered
        final String tmpFile = createTempCsvFile();

        // Act + Assert
        assertThrows(IllegalArgumentException.class,
                () -> controller.importFromFile(tmpFile, "JSON"));
    }

    @Test
    void ensureNullFormatThrowsIllegalArgumentException() {
        // Arrange
        final String tmpFile = createTempCsvFile();

        // Act + Assert
        assertThrows(IllegalArgumentException.class,
                () -> controller.importFromFile(tmpFile, null));
    }

    @Test
    void ensureEachParsedRecordIsDelegatedToRegistrationService() throws IOException {
        // Arrange — importer returns two records
        final WeatherData record1 = mock(WeatherData.class);
        final WeatherData record2 = mock(WeatherData.class);
        when(csvImporter.importFrom(any(InputStream.class))).thenReturn(List.of(record1, record2));
        final String tmpFile = createTempCsvFile();

        // Act
        controller.importFromFile(tmpFile, "CSV");

        // Assert — each record is handed off to the domain service
        verify(registrationService).registerWeatherData(eq(record1), any(BulkImportResult.class));
        verify(registrationService).registerWeatherData(eq(record2), any(BulkImportResult.class));
    }

    @Test
    void ensureEmptyFileReturnsResultWithAllZeros() throws IOException {
        // Arrange — importer returns no records (file has only a header)
        when(csvImporter.importFrom(any(InputStream.class))).thenReturn(List.of());
        final String tmpFile = createTempCsvFile();

        // Act
        final BulkImportResult result = controller.importFromFile(tmpFile, "CSV");

        // Assert
        assertEquals(0, result.success());
        assertEquals(0, result.skipped());
        assertEquals(0, result.errors());
        verify(registrationService, never()).registerWeatherData(any(), any());
    }

    // -------------------------------------------------------------------------
    // helpers
    // -------------------------------------------------------------------------

    /**
     * Writes a minimal CSV file to the system temp directory and returns its path.
     * The content is just the header — the actual parsing is mocked on the importer.
     */
    private static String createTempCsvFile() {
        try {
            final java.io.File tmp = java.io.File.createTempFile("weather_test_", ".csv");
            tmp.deleteOnExit();
            try (final java.io.FileWriter fw = new java.io.FileWriter(tmp)) {
                fw.write("area_code,reference_date,source,wind_speed_ms,wind_direction_deg,"
                        + "visibility_km,precipitation_type,precipitation_intensity_mm_h,"
                        + "temperature_celsius\n");
            }
            return tmp.getAbsolutePath();
        } catch (final IOException e) {
            throw new RuntimeException("Could not create temp CSV file for test", e);
        }
    }
}
