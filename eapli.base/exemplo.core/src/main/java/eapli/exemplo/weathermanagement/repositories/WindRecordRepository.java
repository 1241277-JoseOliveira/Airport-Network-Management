package eapli.exemplo.weathermanagement.repositories;

import eapli.exemplo.weathermanagement.domain.WindRecord;
import eapli.framework.domain.repositories.DomainRepository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/**
 * Repository for {@link WindRecord} aggregates.
 *
 * <p>Provides a duplicate-check method that mirrors the unique constraint
 * defined on the {@code WIND_RECORD} table.
 */
public interface WindRecordRepository extends DomainRepository<Long, WindRecord> {

    /**
     * Returns {@code true} if a record already exists for the given combination
     * of all unique-constraint fields.
     *
     * @param acaCode  ACA code
     * @param source   source identifier (file name without extension)
     * @param startLat start latitude
     * @param startLon start longitude
     * @param endLat   end latitude
     * @param endLon   end longitude
     * @param minFeet  lower altitude bound
     * @param maxFeet  upper altitude bound
     * @param date     reference date
     * @param start    start time of the window
     * @param end      end time of the window
     * @return {@code true} if a duplicate exists
     */
    boolean existsByKey(String acaCode, String source,
                        double startLat, double startLon,
                        double endLat, double endLon,
                        int minFeet, int maxFeet,
                        LocalDate date, LocalTime start, LocalTime end);

    /**
     * Finds wind records for a specific ACA and reference date.
     *
     * @param acaCode ACA code
     * @param date    reference date
     * @return a list of wind records matching the criteria
     */
    List<WindRecord> findByAcaCodeAndDate(String acaCode, LocalDate date);

    /**
     * Finds wind records for a specific ACA.
     *
     * @param acaCode ACA code
     * @return a list of wind records matching the criteria
     */
    List<WindRecord> findByAcaCode(String acaCode);
}
