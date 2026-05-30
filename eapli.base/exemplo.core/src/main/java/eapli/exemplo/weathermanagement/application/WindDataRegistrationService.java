package eapli.exemplo.weathermanagement.application;

import eapli.exemplo.weathermanagement.domain.WindRecord;
import eapli.exemplo.weathermanagement.repositories.WindRecordRepository;
import eapli.framework.domain.services.DomainService;

/**
 * Domain Service responsible for enforcing business rules when persisting a
 * single {@link WindRecord} during a bulk import.
 *
 * <p>Business rules:
 * <ol>
 *   <li>A record is a duplicate if an identical entry already exists for the
 *       same (acaCode, source, segment, altitudeSlot, timeWindow). Duplicates
 *       are skipped (not an error).</li>
 *   <li>Records from the same segment but from a different source are NOT
 *       duplicates and must both be persisted.</li>
 *   <li>If no duplicate exists, the record is saved and counted as a
 *       success.</li>
 * </ol>
 *
 * <p>Outcomes are accumulated in the supplied {@link BulkImportResult} so that
 * the caller can continue processing remaining records without throwing
 * exceptions.
 */
@DomainService
public class WindDataRegistrationService {

    private final WindRecordRepository windRecordRepository;

    /**
     * Creates the service with the required repository.
     *
     * @param windRecordRepository must not be null
     */
    public WindDataRegistrationService(final WindRecordRepository windRecordRepository) {
        if (windRecordRepository == null) {
            throw new IllegalArgumentException("windRecordRepository must not be null.");
        }
        this.windRecordRepository = windRecordRepository;
    }

    /**
     * Attempts to register the given {@link WindRecord} and records the outcome
     * in {@code result}.
     *
     * @param record the wind record to persist; must not be null
     * @param result accumulator; must not be null
     */
    public void register(final WindRecord record, final BulkImportResult result) {
        if (record == null) {
            throw new IllegalArgumentException("record must not be null.");
        }
        if (result == null) {
            throw new IllegalArgumentException("result must not be null.");
        }

        final boolean duplicate = windRecordRepository.existsByKey(
                record.acaCode(),
                record.source(),
                record.segment().startLat(),
                record.segment().startLon(),
                record.segment().endLat(),
                record.segment().endLon(),
                record.altitudeSlot().minFeet(),
                record.altitudeSlot().maxFeet(),
                record.timeWindow().date(),
                record.timeWindow().start(),
                record.timeWindow().end());

        if (duplicate) {
            result.incrementSkipped();
            return;
        }

        windRecordRepository.save(record);
        result.incrementSuccess();
    }
}
