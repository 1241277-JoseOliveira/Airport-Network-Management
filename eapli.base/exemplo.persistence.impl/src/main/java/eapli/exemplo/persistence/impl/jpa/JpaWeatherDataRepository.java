package eapli.exemplo.persistence.impl.jpa;

import eapli.exemplo.Application;
import eapli.exemplo.aircontrolarea.domain.AreaCode;
import eapli.exemplo.weathermanagement.domain.WeatherData;
import eapli.exemplo.weathermanagement.repositories.WeatherDataRepository;
import eapli.framework.domain.repositories.TransactionalContext;
import eapli.framework.infrastructure.repositories.impl.jpa.JpaAutoTxRepository;
import jakarta.persistence.TypedQuery;

import java.time.LocalDate;

public class JpaWeatherDataRepository
        extends JpaAutoTxRepository<WeatherData, Long, Long>
        implements WeatherDataRepository {

    public JpaWeatherDataRepository(final TransactionalContext autoTx) {
        super(autoTx, "id");
    }

    public JpaWeatherDataRepository(final String puname) {
        super(puname, Application.settings().getExtendedPersistenceProperties(), "id");
    }

    @Override
    public boolean existsByAreaCodeAndReferenceDateAndSource(final String areaCode,
                                                               final LocalDate referenceDate,
                                                               final String source) {
        final TypedQuery<Long> q = entityManager().createQuery(
                "SELECT COUNT(w) FROM WeatherData w " +
                "WHERE w.areaCode.code = :areaCode AND w.referenceDate = :referenceDate AND w.source = :source",
                Long.class);
        q.setParameter("areaCode", areaCode);
        q.setParameter("referenceDate", referenceDate);
        q.setParameter("source", source);
        return q.getSingleResult() > 0;
    }
    @Override
    public Iterable<WeatherData> findByAreaCodeAndDate(final AreaCode areaCode, final LocalDate referenceDate) {
        final TypedQuery<WeatherData> q = entityManager().createQuery(
                "SELECT w FROM WeatherData w " +
                        "WHERE w.areaCode.code = :areaCode AND w.referenceDate = :referenceDate",
                WeatherData.class);
        q.setParameter("areaCode", areaCode.toString());
        q.setParameter("referenceDate", referenceDate);
        return q.getResultList();
    }

    @Override
    public Iterable<WeatherData> findByAreaCode(final AreaCode areaCode) {
        final TypedQuery<WeatherData> q = entityManager().createQuery(
                "SELECT w FROM WeatherData w " +
                        "WHERE w.areaCode.code = :areaCode",
                WeatherData.class);
        q.setParameter("areaCode", areaCode.toString());
        return q.getResultList();
    }
}
