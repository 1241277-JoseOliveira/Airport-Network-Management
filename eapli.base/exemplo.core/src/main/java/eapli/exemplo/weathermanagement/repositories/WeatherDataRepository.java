package eapli.exemplo.weathermanagement.repositories;

import eapli.exemplo.weathermanagement.domain.WeatherData;
import eapli.framework.domain.repositories.DomainRepository;

import java.time.LocalDate;

public interface WeatherDataRepository extends DomainRepository<Long, WeatherData> {

    boolean existsByAreaCodeAndReferenceDateAndSource(String areaCode, LocalDate referenceDate, String source);
}
