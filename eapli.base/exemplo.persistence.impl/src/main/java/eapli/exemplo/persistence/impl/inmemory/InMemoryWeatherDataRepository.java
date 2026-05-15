package eapli.exemplo.persistence.impl.inmemory;

import eapli.exemplo.weathermanagement.domain.WeatherData;
import eapli.exemplo.weathermanagement.repositories.WeatherDataRepository;
import eapli.framework.infrastructure.repositories.impl.inmemory.InMemoryDomainRepository;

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
}
