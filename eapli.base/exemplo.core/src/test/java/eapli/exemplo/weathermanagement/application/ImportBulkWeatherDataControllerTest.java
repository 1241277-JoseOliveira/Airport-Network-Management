package eapli.exemplo.weathermanagement.application;

import eapli.exemplo.usermanagement.domain.AlSafeRoles;
import eapli.exemplo.weathermanagement.application.importer.CsvWindDataImporter;
import eapli.exemplo.weathermanagement.domain.AltitudeSlot;
import eapli.exemplo.weathermanagement.domain.GeographicSegment;
import eapli.exemplo.weathermanagement.domain.TimeWindow;
import eapli.exemplo.weathermanagement.domain.WindRecord;
import eapli.exemplo.weathermanagement.domain.WindVector;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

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
    private WindDataRegistrationService registrationService;

    private ImportBulkWeatherDataController controller;

    @BeforeEach
    void setUp() {
        controller = new ImportBulkWeatherDataController(authz, registrationService);
    }

    // -------------------------------------------------------------------------
    // Authorization
    // -------------------------------------------------------------------------

    @Test
    void ensureAuthorizationIsEnforced() {
        // Arrange
        final String tmpFile = createTempCsvFile();

        // Act
        controller.importFromFile(tmpFile);

        // Assert
        verify(authz).ensureAuthenticatedUserHasAnyOf(
                AlSafeRoles.WEATHER_PERSON,
                AlSafeRoles.BACKOFFICE_OPERATOR,
                AlSafeRoles.POWER_USER);
    }

    // -------------------------------------------------------------------------
    // Source file name extraction
    // -------------------------------------------------------------------------

    @Test
    void ensureSourceFileNameIsExtractedFromPath() {
        // Arrange
        final String filePath = "/data/CW_WeatherData_v0.csv";

        // Act
        final String extracted = ImportBulkWeatherDataController.extractSourceFileName(filePath);

        // Assert
        assertEquals("CW_WeatherData_v0", extracted);
    }

    @Test
    void ensureSourceFileNameWithoutExtension() {
        // Arrange — file has no dot
        final String filePath = "/data/myfile";

        // Act
        final String extracted = ImportBulkWeatherDataController.extractSourceFileName(filePath);

        // Assert
        assertEquals("myfile", extracted);
    }

    // -------------------------------------------------------------------------
    // IOException handling
    // -------------------------------------------------------------------------

    @Test
    void ensureIOExceptionAddsErrorToResult() {
        // Arrange — path points to a file that does not exist
        final String nonExistentPath = "/this/file/does/not/exist/data.csv";

        // Act
        final BulkImportResult result = controller.importFromFile(nonExistentPath);

        // Assert — no exception thrown; error recorded in result
        assertEquals(0, result.success());
        assertEquals(0, result.skipped());
        assertEquals(1, result.errors());
        assertFalse(result.errorMessages().isEmpty());
    }

    // -------------------------------------------------------------------------
    // Empty file returns all-zero result
    // -------------------------------------------------------------------------

    @Test
    void ensureEmptyFileReturnsAllZeroResult() {
        // Arrange — CSV with only a header line
        final String tmpFile = createTempCsvFile();

        // Act
        final BulkImportResult result = controller.importFromFile(tmpFile);

        // Assert
        assertEquals(0, result.success());
        assertEquals(0, result.skipped());
        assertEquals(0, result.errors());
        verify(registrationService, never()).register(any(), any());
    }

    // -------------------------------------------------------------------------
    // Each parsed record is delegated to the service
    // -------------------------------------------------------------------------

    @Test
    void ensureEachParsedRecordIsDelegatedToService() {
        // Arrange — file with two valid data rows
        final String tmpFile = createTempCsvFileWithRows(2);

        // Act
        controller.importFromFile(tmpFile);

        // Assert
        verify(registrationService, times(2)).register(any(WindRecord.class), any(BulkImportResult.class));
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    private static String createTempCsvFile() {
        try {
            final java.io.File tmp = java.io.File.createTempFile("wind_test_", ".csv");
            tmp.deleteOnExit();
            try (final java.io.FileWriter fw = new java.io.FileWriter(tmp)) {
                fw.write("ACA,Lat.,Long.,Lat.,Long.,Alt_inf (ft),Alt_Sup (ft),"
                        + "Direction (degree),Value (knot),Day,Star,End\n");
            }
            return tmp.getAbsolutePath();
        } catch (final IOException e) {
            throw new RuntimeException("Could not create temp CSV file for test", e);
        }
    }

    private static String createTempCsvFileWithRows(final int rows) {
        try {
            final java.io.File tmp = java.io.File.createTempFile("wind_test_rows_", ".csv");
            tmp.deleteOnExit();
            try (final java.io.FileWriter fw = new java.io.FileWriter(tmp)) {
                fw.write("ACA,Lat.,Long.,Lat.,Long.,Alt_inf (ft),Alt_Sup (ft),"
                        + "Direction (degree),Value (knot),Day,Star,End\n");
                for (int i = 0; i < rows; i++) {
                    fw.write("121,\"43,840454\",\"-9,795711\",\"40,225\",\"-7,9501\","
                            + "0,1000,90,25,6/22/2026,5:00,7:30\n");
                }
            }
            return tmp.getAbsolutePath();
        } catch (final IOException e) {
            throw new RuntimeException("Could not create temp CSV file for test", e);
        }
    }
}
