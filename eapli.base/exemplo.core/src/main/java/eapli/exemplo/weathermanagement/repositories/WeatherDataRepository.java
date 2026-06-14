package eapli.exemplo.weathermanagement.repositories;

import eapli.exemplo.aircontrolarea.domain.AreaCode;
import eapli.exemplo.weathermanagement.domain.WeatherData;
import eapli.framework.domain.repositories.DomainRepository;

import java.time.LocalDate;

public interface WeatherDataRepository extends DomainRepository<Long, WeatherData> {

    boolean existsByAreaCodeAndReferenceDateAndSource(String areaCode, LocalDate referenceDate, String source);


    /**
     * Specialized Finder (Ubiquitous Language): returns all weather data records
     * for a given Air Control Area and reference date.
     * <p>
     * Used by US043 to consult weather data by area and date.
     * </p>
     *
     * @param areaCode      the area code of the Air Control Area
     * @param referenceDate the reference date
     * @return all matching WeatherData records, or empty if none exist
     */
    Iterable<WeatherData> findByAreaCodeAndDate(AreaCode areaCode, LocalDate referenceDate);

    Iterable<WeatherData> findByAreaCode(AreaCode areaCode);
}
