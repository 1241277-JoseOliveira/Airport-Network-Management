package eapli.exemplo.weathermanagement.application;

import eapli.exemplo.infrastructure.persistence.PersistenceContext;
import eapli.exemplo.usermanagement.domain.AlSafeRoles;
import eapli.exemplo.weathermanagement.application.importer.CsvWindDataImporter;
import eapli.exemplo.weathermanagement.domain.WindRecord;
import eapli.exemplo.weathermanagement.repositories.WindRecordRepository;
import eapli.framework.application.UseCaseController;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.List;

/**
 * Application-layer controller for US042 — Import Bulk Wind Weather Data.
 *
 * <p>Orchestrates the import pipeline:
 * <ol>
 *   <li>Enforces authorisation.</li>
 *   <li>Extracts the source file name from the supplied path.</li>
 *   <li>Delegates CSV parsing to {@link CsvWindDataImporter}.</li>
 *   <li>Delegates domain-rule enforcement to {@link WindDataRegistrationService}.</li>
 *   <li>Collects and returns a {@link BulkImportResult} summary.</li>
 * </ol>
 */
@UseCaseController
public class ImportBulkWeatherDataController {

    private final AuthorizationService authz;
    private final WindDataRegistrationService registrationService;

    // -------------------------------------------------------------------------
    // Production constructor — wires dependencies from PersistenceContext
    // -------------------------------------------------------------------------

    public ImportBulkWeatherDataController() {
        this.authz = AuthzRegistry.authorizationService();
        final WindRecordRepository repo = PersistenceContext.repositories().windRecords();
        this.registrationService = new WindDataRegistrationService(repo);
    }

    // -------------------------------------------------------------------------
    // DI / test constructor — all dependencies injected explicitly
    // -------------------------------------------------------------------------

    public ImportBulkWeatherDataController(final AuthorizationService authz,
                                           final WindDataRegistrationService registrationService) {
        this.authz = authz;
        this.registrationService = registrationService;
    }

    // -------------------------------------------------------------------------
    // Main use-case method
    // -------------------------------------------------------------------------

    /**
     * Imports wind records from the CSV file at the given path.
     *
     * <p>The source identifier embedded in each {@link WindRecord} is the file
     * name without extension (e.g. {@code "CW_WeatherData_v0"}).
     *
     * @param filePath absolute or relative path to the CSV file
     * @return a {@link BulkImportResult} summarising successes, skips, and errors
     */
    public BulkImportResult importFromFile(final String filePath) {
        authz.ensureAuthenticatedUserHasAnyOf(
                AlSafeRoles.WEATHER_PERSON,
                AlSafeRoles.BACKOFFICE_OPERATOR,
                AlSafeRoles.POWER_USER);

        final BulkImportResult result = new BulkImportResult();

        // Extract source file name without extension
        final String sourceFileName = extractSourceFileName(filePath);
        final CsvWindDataImporter importer = new CsvWindDataImporter(sourceFileName);

        try (final FileInputStream stream = new FileInputStream(filePath)) {
            final List<WindRecord> records = importer.importFrom(stream);
            for (final WindRecord record : records) {
                registrationService.register(record, result);
            }
        } catch (final IOException e) {
            result.addError("I/O error reading '" + filePath + "': " + e.getMessage());
        }

        return result;
    }

    // -------------------------------------------------------------------------
    // Private helpers
    // -------------------------------------------------------------------------

    /**
     * Extracts the file name without its extension from a full path.
     *
     * <p>Example: {@code "/data/CW_WeatherData_v0.csv"} → {@code "CW_WeatherData_v0"}
     */
    static String extractSourceFileName(final String filePath) {
        final String name = new File(filePath).getName();
        final int dotIdx = name.lastIndexOf('.');
        return dotIdx > 0 ? name.substring(0, dotIdx) : name;
    }
}
