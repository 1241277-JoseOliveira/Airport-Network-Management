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
import eapli.exemplo.weathermanagement.repositories.WindRecordRepository;
import eapli.exemplo.weathermanagement.domain.WindRecord;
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
    private final WindRecordRepository windRepo;

    public ConsultWeatherDataController() {
        this.authz = AuthzRegistry.authorizationService();
        this.weatherRepo = PersistenceContext.repositories().weatherData();
        this.areaRepo = PersistenceContext.repositories().airControlAreas();
        this.windRepo = PersistenceContext.repositories().windRecords();
    }

    public ConsultWeatherDataController(final AuthorizationService authz,
                                        final WeatherDataRepository weatherRepo,
                                        final AirControlAreaRepository areaRepo,
                                        final WindRecordRepository windRepo) {
        this.authz = authz;
        this.weatherRepo = weatherRepo;
        this.areaRepo = areaRepo;
        this.windRepo = windRepo;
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
        final Iterable<WindRecord> windRecords = windRepo.findByAcaCodeAndDate(areaCodeValue, referenceDate);

        final List<WeatherDataDTO> result = new ArrayList<>();
        for (final WeatherData wd : records) {
            result.add(toDTO(wd));
        }
        
        result.addAll(groupWindRecordsToDTO(windRecords));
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
        final Iterable<WindRecord> windRecords = windRepo.findByAcaCode(areaCodeValue);

        final List<WeatherDataDTO> result = new ArrayList<>();
        for (final WeatherData wd : records) {
            result.add(toDTO(wd));
        }
        
        result.addAll(groupWindRecordsToDTO(windRecords));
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

    private List<WeatherDataDTO> groupWindRecordsToDTO(Iterable<WindRecord> records) {
        // Group by Source + Date
        java.util.Map<String, List<WindRecord>> grouped = new java.util.HashMap<>();
        for (WindRecord r : records) {
            String key = r.source() + "_" + r.timeWindow().date().toString() + "_" + r.acaCode();
            grouped.computeIfAbsent(key, k -> new ArrayList<>()).add(r);
        }

        List<WeatherDataDTO> result = new ArrayList<>();
        for (List<WindRecord> group : grouped.values()) {
            if (group.isEmpty()) continue;
            WindRecord first = group.get(0);
            
            List<String> conditions = new ArrayList<>();
            for (WindRecord r : group) {
                String alt = "Alt: " + r.altitudeSlot().minFeet() + "-" + r.altitudeSlot().maxFeet() + "ft";
                String time = "Time: " + r.timeWindow().start() + "-" + r.timeWindow().end();
                String cond = String.format(java.util.Locale.US, "Wind: %.1fkts @ %.1fº (%s, %s) | Visibility: High Alt N/A | Precip: High Alt N/A | Temp: High Alt N/A",
                        r.wind().speedKnots(), r.wind().directionDeg(), alt, time);
                conditions.add(cond);
            }
            
            result.add(new WeatherDataDTO(
                    first.acaCode(),
                    first.timeWindow().date(),
                    first.source() + " (Bulk Import)",
                    conditions
            ));
        }
        return result;
    }
}
