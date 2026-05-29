package eapli.exemplo.weathermanagement.domain;

import eapli.exemplo.aircontrolarea.domain.AirControlArea;
import eapli.exemplo.aircontrolarea.repositories.AirControlAreaRepository;
import eapli.exemplo.weathermanagement.application.BulkImportResult;
import eapli.exemplo.weathermanagement.repositories.WeatherDataRepository;
import eapli.framework.domain.services.DomainService;

/**
 * Domain Service responsible for the business rules that guard the persistence
 * of a single {@link WeatherData} record during a bulk import.
 *
 * <p>Business rules enforced:
 * <ol>
 *   <li>The referenced {@link eapli.exemplo.aircontrolarea.domain.AirControlArea}
 *       must already exist in the repository.</li>
 *   <li>No duplicate record may exist for the same
 *       {@code (areaCode, referenceDate, source)} triple.</li>
 *   <li>If both checks pass, the record is persisted and counted as a success.</li>
 * </ol>
 *
 * <p>Outcomes are recorded in the supplied {@link BulkImportResult} rather than
 * thrown as exceptions, so that the caller can continue processing remaining records.
 */
@DomainService
public class WeatherDataRegistrationService {

    private final WeatherDataRepository weatherRepository;
    private final AirControlAreaRepository areaRepository;

    /**
     * Creates a new service with the required repositories.
     *
     * @param weatherRepository the repository used to check duplicates and persist records
     * @param areaRepository    the repository used to verify that the referenced area exists
     */
    public WeatherDataRegistrationService(final WeatherDataRepository weatherRepository,
                                          final AirControlAreaRepository areaRepository) {
        if (weatherRepository == null) {
            throw new IllegalArgumentException("weatherRepository must not be null");
        }
        if (areaRepository == null) {
            throw new IllegalArgumentException("areaRepository must not be null");
        }
        this.weatherRepository = weatherRepository;
        this.areaRepository = areaRepository;
    }

    /**
     * Attempts to register the given {@link WeatherData} record and records the
     * outcome — success, skipped, or error — in {@code result}.
     *
     * @param data   the weather record to persist; must not be null
     * @param result the accumulator into which the outcome is recorded; must not be null
     */
    public void registerWeatherData(final WeatherData data, final BulkImportResult result) {
        if (data == null) {
            throw new IllegalArgumentException("data must not be null");
        }
        if (result == null) {
            throw new IllegalArgumentException("result must not be null");
        }

        // Rule 1 — referenced Air Control Area must exist
        if (!areaExists(data.areaCode().toString())) {
            result.addError("Air Control Area not found: " + data.areaCode());
            return;
        }

        // Rule 2 — no duplicate for (areaCode, referenceDate, source)
        if (weatherRepository.existsByAreaCodeAndReferenceDateAndSource(
                data.areaCode().toString(), data.referenceDate(), data.source())) {
            result.incrementSkipped();
            return;
        }

        // Rule 3 — persist and record success
        weatherRepository.save(data);
        result.incrementSuccess();
    }

    // -------------------------------------------------------------------------
    // private helpers
    // -------------------------------------------------------------------------

    private boolean areaExists(final String areaCode) {
        for (final AirControlArea area : areaRepository.findAll()) {
            if (area.areaCode().toString().equals(areaCode)) {
                return true;
            }
        }
        return false;
    }
}
