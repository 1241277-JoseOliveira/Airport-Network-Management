package eapli.exemplo.persistence.impl.jpa;

import eapli.exemplo.Application;
import eapli.exemplo.weathermanagement.domain.WindRecord;
import eapli.exemplo.weathermanagement.repositories.WindRecordRepository;
import eapli.framework.infrastructure.repositories.impl.jpa.JpaAutoTxRepository;
import jakarta.persistence.TypedQuery;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/**
 * JPA implementation of {@link WindRecordRepository}.
 */
public class JpaWindRecordRepository
        extends JpaAutoTxRepository<WindRecord, Long, Long>
        implements WindRecordRepository {

    public JpaWindRecordRepository(final String puname) {
        super(puname, Application.settings().getExtendedPersistenceProperties(), "id");
    }

    @Override
    public boolean existsByKey(final String acaCode, final String source,
                               final double startLat, final double startLon,
                               final double endLat, final double endLon,
                               final int minFeet, final int maxFeet,
                               final LocalDate date, final LocalTime start, final LocalTime end) {
        final TypedQuery<Long> q = entityManager().createQuery(
                "SELECT COUNT(w) FROM WindRecord w " +
                "WHERE w.acaCode = :acaCode " +
                "  AND w.source = :source " +
                "  AND w.segment.startLat = :startLat " +
                "  AND w.segment.startLon = :startLon " +
                "  AND w.segment.endLat = :endLat " +
                "  AND w.segment.endLon = :endLon " +
                "  AND w.altitudeSlot.minFeet = :minFeet " +
                "  AND w.altitudeSlot.maxFeet = :maxFeet " +
                "  AND w.timeWindow.date = :date " +
                "  AND w.timeWindow.start = :start " +
                "  AND w.timeWindow.end = :end",
                Long.class);
        q.setParameter("acaCode",  acaCode);
        q.setParameter("source",   source);
        q.setParameter("startLat", startLat);
        q.setParameter("startLon", startLon);
        q.setParameter("endLat",   endLat);
        q.setParameter("endLon",   endLon);
        q.setParameter("minFeet",  minFeet);
        q.setParameter("maxFeet",  maxFeet);
        q.setParameter("date",     date);
        q.setParameter("start",    start);
        q.setParameter("end",      end);
        return q.getSingleResult() > 0;
    }

    @Override
    public List<WindRecord> findByAcaCodeAndDate(final String acaCode, final LocalDate date) {
        final TypedQuery<WindRecord> q = entityManager().createQuery(
                "SELECT w FROM WindRecord w WHERE w.acaCode = :acaCode AND w.timeWindow.date = :date",
                WindRecord.class);
        q.setParameter("acaCode", acaCode);
        q.setParameter("date", date);
        return q.getResultList();
    }

    @Override
    public List<WindRecord> findByAcaCode(final String acaCode) {
        final TypedQuery<WindRecord> q = entityManager().createQuery(
                "SELECT w FROM WindRecord w WHERE w.acaCode = :acaCode",
                WindRecord.class);
        q.setParameter("acaCode", acaCode);
        return q.getResultList();
    }
}
