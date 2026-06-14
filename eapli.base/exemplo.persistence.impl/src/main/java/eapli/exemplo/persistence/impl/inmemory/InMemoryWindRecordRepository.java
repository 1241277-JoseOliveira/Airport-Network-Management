package eapli.exemplo.persistence.impl.inmemory;

import eapli.exemplo.weathermanagement.domain.WindRecord;
import eapli.exemplo.weathermanagement.repositories.WindRecordRepository;
import eapli.framework.infrastructure.repositories.impl.inmemory.InMemoryDomainRepository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * In-memory implementation of {@link WindRecordRepository} for testing.
 */
public class InMemoryWindRecordRepository
        extends InMemoryDomainRepository<WindRecord, Long>
        implements WindRecordRepository {

    @Override
    public boolean existsByKey(final String acaCode, final String source,
                               final double startLat, final double startLon,
                               final double endLat, final double endLon,
                               final int minFeet, final int maxFeet,
                               final LocalDate date, final LocalTime start, final LocalTime end) {
        for (final WindRecord r : findAll()) {
            if (r.acaCode().equals(acaCode)
                    && r.source().equals(source)
                    && Double.compare(r.segment().startLat(), startLat) == 0
                    && Double.compare(r.segment().startLon(), startLon) == 0
                    && Double.compare(r.segment().endLat(),   endLat)   == 0
                    && Double.compare(r.segment().endLon(),   endLon)   == 0
                    && r.altitudeSlot().minFeet() == minFeet
                    && r.altitudeSlot().maxFeet() == maxFeet
                    && r.timeWindow().date().equals(date)
                    && r.timeWindow().start().equals(start)
                    && r.timeWindow().end().equals(end)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public List<WindRecord> findByAcaCodeAndDate(final String acaCode, final LocalDate date) {
        final List<WindRecord> result = new ArrayList<>();
        for (final WindRecord r : findAll()) {
            if (r.acaCode().equals(acaCode) && r.timeWindow().date().equals(date)) {
                result.add(r);
            }
        }
        return result;
    }

    @Override
    public List<WindRecord> findByAcaCode(final String acaCode) {
        final List<WindRecord> result = new ArrayList<>();
        for (final WindRecord r : findAll()) {
            if (r.acaCode().equals(acaCode)) {
                result.add(r);
            }
        }
        return result;
    }
}
