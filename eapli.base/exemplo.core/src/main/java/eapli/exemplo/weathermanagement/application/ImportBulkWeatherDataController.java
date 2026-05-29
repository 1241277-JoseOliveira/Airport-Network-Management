package eapli.exemplo.weathermanagement.application;

import eapli.exemplo.aircontrolarea.repositories.AirControlAreaRepository;
import eapli.exemplo.infrastructure.persistence.PersistenceContext;
import eapli.exemplo.usermanagement.domain.AlSafeRoles;
import eapli.exemplo.weathermanagement.application.importer.CsvWeatherDataImporter;
import eapli.exemplo.weathermanagement.application.importer.WeatherDataImporter;
import eapli.exemplo.weathermanagement.domain.WeatherData;
import eapli.exemplo.weathermanagement.domain.WeatherDataRegistrationService;
import eapli.exemplo.weathermanagement.repositories.WeatherDataRepository;
import eapli.framework.application.UseCaseController;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Map;

/**
 * Application-layer controller for US042 — Import Bulk Weather Data.
 *
 * <p>Orchestrates the import pipeline:
 * <ol>
 *   <li>Enforces authorisation.</li>
 *   <li>Selects the correct {@link WeatherDataImporter} based on the requested format.</li>
 *   <li>Delegates domain-rule enforcement to {@link WeatherDataRegistrationService}.</li>
 *   <li>Collects and returns a {@link BulkImportResult} summary.</li>
 * </ol>
 */
@UseCaseController
public class ImportBulkWeatherDataController {

    private final AuthorizationService authz;
    private final WeatherDataRegistrationService registrationService;
    private final Map<String, WeatherDataImporter> importers;

    // -------------------------------------------------------------------------
    // production constructor — wires everything from PersistenceContext
    // -------------------------------------------------------------------------

    public ImportBulkWeatherDataController() {
        this.authz = AuthzRegistry.authorizationService();
        final WeatherDataRepository weatherRepo = PersistenceContext.repositories().weatherData();
        final AirControlAreaRepository areaRepo = PersistenceContext.repositories().airControlAreas();
        this.registrationService = new WeatherDataRegistrationService(weatherRepo, areaRepo);
        this.importers = buildImporterRegistry();
    }

    // -------------------------------------------------------------------------
    // test / DI constructor — accepts all dependencies explicitly
    // -------------------------------------------------------------------------

    public ImportBulkWeatherDataController(final AuthorizationService authz,
                                           final WeatherDataRegistrationService registrationService,
                                           final List<WeatherDataImporter> importerList) {
        this.authz = authz;
        this.registrationService = registrationService;
        this.importers = buildImporterRegistry(importerList);
    }

    // -------------------------------------------------------------------------
    // main use-case method
    // -------------------------------------------------------------------------

    /**
     * Imports weather data records from the file at {@code filePath} using the
     * importer for the given {@code format} (e.g., {@code "CSV"}).
     *
     * @param filePath the absolute or relative path of the data file to import
     * @param format   the case-insensitive format identifier (e.g., {@code "CSV"})
     * @return a {@link BulkImportResult} summarising how many records were
     *         imported, skipped, or rejected
     * @throws IllegalArgumentException if {@code format} is not supported
     * @throws IOException              if the file cannot be opened or read
     */
    public BulkImportResult importFromFile(final String filePath, final String format)
            throws IOException {

        authz.ensureAuthenticatedUserHasAnyOf(
                AlSafeRoles.WEATHER_PERSON,
                AlSafeRoles.BACKOFFICE_OPERATOR,
                AlSafeRoles.POWER_USER);

        final String normalizedFormat = format == null ? "" : format.trim().toUpperCase();
        final WeatherDataImporter importer = importers.get(normalizedFormat);
        if (importer == null) {
            throw new IllegalArgumentException(
                    "Unsupported import format: '" + format + "'. Supported formats: "
                    + importers.keySet());
        }

        final BulkImportResult result = new BulkImportResult();

        try (final InputStream stream = new FileInputStream(filePath)) {
            final List<WeatherData> records = importer.importFrom(stream);
            for (final WeatherData data : records) {
                registrationService.registerWeatherData(data, result);
            }
        }

        return result;
    }

    // -------------------------------------------------------------------------
    // private helpers
    // -------------------------------------------------------------------------

    private static Map<String, WeatherDataImporter> buildImporterRegistry() {
        return buildImporterRegistry(List.of(new CsvWeatherDataImporter()));
    }

    private static Map<String, WeatherDataImporter> buildImporterRegistry(
            final List<WeatherDataImporter> importerList) {
        final java.util.LinkedHashMap<String, WeatherDataImporter> map = new java.util.LinkedHashMap<>();
        for (final WeatherDataImporter imp : importerList) {
            map.put(imp.supportedFormat().toUpperCase(), imp);
        }
        return map;
    }
}
