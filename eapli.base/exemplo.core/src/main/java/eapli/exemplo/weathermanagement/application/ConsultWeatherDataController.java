package eapli.exemplo.weathermanagement.application;

import eapli.exemplo.aircontrolarea.domain.AirControlArea;
import eapli.exemplo.aircontrolarea.domain.AreaCode;
import eapli.exemplo.aircontrolarea.repositories.AirControlAreaRepository;
import eapli.exemplo.infrastructure.persistence.PersistenceContext;
import eapli.exemplo.usermanagement.domain.AlSafeRoles;
import eapli.exemplo.weathermanagement.domain.AreaWeatherCondition;
import eapli.exemplo.weathermanagement.domain.WeatherData;
import eapli.exemplo.weathermanagement.dto.WeatherDataDTO;
import eapli.exemplo.weathermanagement.repositories.WeatherDataRepository;
import eapli.framework.application.UseCaseController;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Application Layer Controller for US043 — Consult Weather Data.
 * <p>
 * Allows Weather Persons, Pilots, and Flight Control Operators to consult
 * weather data for a given Air Control Area and reference date.
 * The operation is read-only — no data is modified.
 * </p>
 *
 * @author US043
 */
@UseCaseController
public class ConsultWeatherDataController {

    private final AuthorizationService authz;
    private final WeatherDataRepository weatherRepo;
    private final AirControlAreaRepository areaRepo;

    public ConsultWeatherDataController() {
        this.authz = AuthzRegistry.authorizationService();
        this.weatherRepo = PersistenceContext.repositories().weatherData();
        this.areaRepo = PersistenceContext.repositories().airControlAreas();
    }

    public ConsultWeatherDataController(final AuthorizationService authz,
                                        final WeatherDataRepository weatherRepo,
                                        final AirControlAreaRepository areaRepo) {
        this.authz = authz;
        this.weatherRepo = weatherRepo;
        this.areaRepo = areaRepo;
    }

    /**
     * Returns all registered Air Control Areas for selection in the UI.
     *
     * @return all Air Control Areas
     */
    public Iterable<AirControlArea> airControlAreas() {
        authz.ensureAuthenticatedUserHasAnyOf(
                AlSafeRoles.WEATHER_PERSON,
                AlSafeRoles.PILOT,
                AlSafeRoles.FLIGHT_CONTROL_OPERATOR);
        return areaRepo.findAll();
    }

    /**
     * Consults weather data for a given Air Control Area code and reference date.
     * <p>
     * AC4: returns all matching records if found.
     * AC5: returns an empty list if no data exists — not an error.
     * AC6: read-only operation.
     * </p>
     *
     * @param areaCodeValue the area code string (e.g. "121")
     * @param referenceDate the reference date
     * @return list of WeatherDataDTOs — empty if no data found
     * @throws IllegalArgumentException if the Air Control Area does not exist
     */
    public List<WeatherDataDTO> consultWeatherData(final String areaCodeValue, final LocalDate referenceDate) {
        authz.ensureAuthenticatedUserHasAnyOf(
                AlSafeRoles.WEATHER_PERSON,
                AlSafeRoles.PILOT,
                AlSafeRoles.FLIGHT_CONTROL_OPERATOR);

        ensureAreaExists(areaCodeValue);

        final AreaCode areaCode = new AreaCode(areaCodeValue);
        final Iterable<WeatherData> records = weatherRepo.findByAreaCodeAndDate(areaCode, referenceDate);

        final List<WeatherDataDTO> result = new ArrayList<>();
        for (final WeatherData wd : records) {
            result.add(toDTO(wd));
        }
        return result;
    }

    public List<WeatherDataDTO> consultWeatherData(final String areaCodeValue) {
        authz.ensureAuthenticatedUserHasAnyOf(
                AlSafeRoles.WEATHER_PERSON,
                AlSafeRoles.PILOT,
                AlSafeRoles.FLIGHT_CONTROL_OPERATOR);

        ensureAreaExists(areaCodeValue);

        final AreaCode areaCode = new AreaCode(areaCodeValue);
        final Iterable<WeatherData> records = weatherRepo.findByAreaCode(areaCode);

        final List<WeatherDataDTO> result = new ArrayList<>();
        for (final WeatherData wd : records) {
            result.add(toDTO(wd));
        }
        return result;
    }

    // ── helpers ──────────────────────────────────────────────────────────────

    private void ensureAreaExists(final String areaCodeValue) {
        for (final AirControlArea area : areaRepo.findAll()) {
            if (area.areaCode().toString().equals(areaCodeValue)) {
                return;
            }
        }
        throw new IllegalArgumentException("Air Control Area not found with code: " + areaCodeValue);
    }

    private WeatherDataDTO toDTO(final WeatherData wd) {
        final List<String> conditionSummaries = new ArrayList<>();
        for (final AreaWeatherCondition c : wd.conditions()) {
            conditionSummaries.add(c.toString());
        }
        return new WeatherDataDTO(
                wd.areaCode().toString(),
                wd.referenceDate(),
                wd.source(),
                conditionSummaries);
    }
}
