package eapli.exemplo.persistence.impl.inmemory;

import eapli.exemplo.weathermanagement.domain.WeatherData;
import eapli.exemplo.weathermanagement.repositories.WeatherDataRepository;
import eapli.framework.infrastructure.repositories.impl.inmemory.InMemoryDomainRepository;
import eapli.exemplo.aircontrolarea.domain.AreaCode;
import java.util.ArrayList;
import java.util.List;

import java.time.LocalDate;

public class InMemoryWeatherDataRepository
        extends InMemoryDomainRepository<WeatherData, Long>
        implements WeatherDataRepository {

    static {
        InMemoryInitializer.init();
    }

    @Override
    public boolean existsByAreaCodeAndReferenceDateAndSource(final String areaCode,
                                                               final LocalDate referenceDate,
                                                               final String source) {
        for (final WeatherData data : findAll()) {
            if (data.areaCode().toString().equals(areaCode)
                    && data.referenceDate().equals(referenceDate)
                    && data.source().equals(source)) {
                return true;
            }
        }
        return false;
    }
    @Override
    public Iterable<WeatherData> findByAreaCodeAndDate(final AreaCode areaCode, final LocalDate referenceDate) {
        final List<WeatherData> result = new ArrayList<>();
        for (final WeatherData data : findAll()) {
            if (data.areaCode().equals(areaCode) && data.referenceDate().equals(referenceDate)) {
                result.add(data);
            }
        }
        return result;
    }

    @Override
    public Iterable<WeatherData> findByAreaCode(final AreaCode areaCode) {
        final List<WeatherData> result = new ArrayList<>();
        for (final WeatherData data : findAll()) {
            if (data.areaCode().equals(areaCode)) {
                result.add(data);
            }
        }
        return result;
    }
}


