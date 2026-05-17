package eapli.exemplo.weathermanagement.application;

import eapli.exemplo.aircontrolarea.domain.AirControlArea;
import eapli.exemplo.aircontrolarea.domain.AreaCode;
import eapli.exemplo.aircontrolarea.repositories.AirControlAreaRepository;
import eapli.exemplo.infrastructure.persistence.PersistenceContext;
import eapli.exemplo.usermanagement.domain.AlSafeRoles;
import eapli.exemplo.weathermanagement.domain.*;
import eapli.exemplo.weathermanagement.repositories.WeatherDataRepository;
import eapli.framework.application.UseCaseController;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * US041 - Register weather data for an air control area.
 */
@UseCaseController
public class RegisterWeatherDataController {

    private final AuthorizationService authz;
    private final WeatherDataRepository weatherRepository;
    private final AirControlAreaRepository areaRepository;

    public RegisterWeatherDataController() {
        this.authz = AuthzRegistry.authorizationService();
        this.weatherRepository = PersistenceContext.repositories().weatherData();
        this.areaRepository = PersistenceContext.repositories().airControlAreas();
    }

    public RegisterWeatherDataController(final AuthorizationService authz,
                                         final WeatherDataRepository weatherRepository,
                                         final AirControlAreaRepository areaRepository) {
        this.authz = authz;
        this.weatherRepository = weatherRepository;
        this.areaRepository = areaRepository;
    }

    public Iterable<AirControlArea> airControlAreas() {
        authz.ensureAuthenticatedUserHasAnyOf(AlSafeRoles.BACKOFFICE_OPERATOR, AlSafeRoles.WEATHER_PERSON, AlSafeRoles.POWER_USER);
        return areaRepository.findAll();
    }

    public WeatherData registerWeatherData(final String areaCodeValue, final LocalDate referenceDate,
                                           final String source, final double windSpeedMs,
                                           final double windDirectionDeg, final double visibilityKm,
                                           final PrecipitationType precipitationType,
                                           final double precipitationIntensity,
                                           final double temperatureCelsius) {
        authz.ensureAuthenticatedUserHasAnyOf(AlSafeRoles.BACKOFFICE_OPERATOR, AlSafeRoles.WEATHER_PERSON, AlSafeRoles.POWER_USER);

        ensureAreaExists(areaCodeValue);

        final String normalizedSource = source == null || source.trim().isEmpty() ? "MANUAL" : source.trim();
        if (weatherRepository.existsByAreaCodeAndReferenceDateAndSource(areaCodeValue, referenceDate, normalizedSource)) {
            throw new IllegalArgumentException(String.format(
                    "Já existem dados meteorológicos para a área %s na data %s com a fonte '%s'. "
                            + "Use outra data ou outra fonte (ex.: MANUAL).",
                    areaCodeValue, referenceDate, normalizedSource));
        }

        final AreaCode areaCode = new AreaCode(areaCodeValue);
        final AreaWeatherCondition condition = new AreaWeatherCondition(
                new WindCondition(windSpeedMs, windDirectionDeg),
                new Visibility(visibilityKm),
                new Precipitation(precipitationType, precipitationIntensity),
                new Temperature(temperatureCelsius));

        final List<AreaWeatherCondition> conditions = new ArrayList<>();
        conditions.add(condition);

        final WeatherData weatherData = new WeatherData(areaCode, referenceDate, normalizedSource, conditions);
        return weatherRepository.save(weatherData);
    }

    private void ensureAreaExists(final String areaCodeValue) {
        for (final AirControlArea area : areaRepository.findAll()) {
            if (area.areaCode().toString().equals(areaCodeValue)) {
                return;
            }
        }
        throw new IllegalArgumentException("Air Control Area not found with code: " + areaCodeValue);
    }
}
