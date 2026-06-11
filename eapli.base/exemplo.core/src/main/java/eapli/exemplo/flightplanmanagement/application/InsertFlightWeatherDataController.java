package eapli.exemplo.flightplanmanagement.application;

import eapli.exemplo.aircontrolarea.domain.AreaCode;
import eapli.exemplo.flightplanmanagement.domain.FlightPlan;
import eapli.exemplo.flightplanmanagement.domain.FlightPlanStatus;
import eapli.exemplo.flightplanmanagement.domain.FlightSegment;
import eapli.exemplo.flightplanmanagement.domain.WindCondition;
import eapli.exemplo.flightplanmanagement.repositories.FlightPlanRepository;
import eapli.exemplo.infrastructure.persistence.PersistenceContext;
import eapli.exemplo.usermanagement.domain.AlSafeRoles;
import eapli.exemplo.weathermanagement.domain.WindRecord;
import eapli.exemplo.weathermanagement.repositories.WindRecordRepository;
import eapli.framework.application.UseCaseController;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import eapli.framework.validations.Preconditions;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Application controller for US082 – Insert weather data in a flight plan.
 *
 * <p>Only an authenticated Pilot may execute this use case.
 *
 * <p>Business rules:
 * <ul>
 *   <li>The pilot may only access flight plans that are in a non-terminal state
 *       (DRAFT or VALIDATED).
 *   <li>If the flight plan was previously validated/tested, inserting new weather
 *       data deems the previous test void and reverts the plan to DRAFT (AC4).
 *   <li>The method returns a descriptive message indicating the outcome, including
 *       whether a previous validation was voided (AC5).
 * </ul>
 */
@UseCaseController
public class InsertFlightWeatherDataController {

    private final AuthorizationService authz;
    private final FlightPlanRepository flightPlanRepository;
    private final WindRecordRepository windRecordRepository;
    private final WeatherMatchingService weatherMatchingService;

    /**
     * Default constructor – uses the singletons provided by the framework and
     * the persistence context. This is the constructor used in production.
     */
    public InsertFlightWeatherDataController() {
        this.authz = AuthzRegistry.authorizationService();
        this.flightPlanRepository = PersistenceContext.repositories().flightPlans();
        this.windRecordRepository = PersistenceContext.repositories().windRecords();
        this.weatherMatchingService = new WeatherMatchingService();
    }

    /**
     * Dependency-injection constructor for unit testing.
     *
     * @param authz                  the authorisation service
     * @param flightPlanRepository   the flight plan repository
     * @param windRecordRepository   the wind record repository
     * @param weatherMatchingService the weather matching service
     */
    public InsertFlightWeatherDataController(final AuthorizationService authz,
                                             final FlightPlanRepository flightPlanRepository,
                                             final WindRecordRepository windRecordRepository,
                                             final WeatherMatchingService weatherMatchingService) {
        this.authz = authz;
        this.flightPlanRepository = flightPlanRepository;
        this.windRecordRepository = windRecordRepository;
        this.weatherMatchingService = weatherMatchingService;
    }

    /**
     * Lists flight plans available for weather data insertion.
     *
     * <p>Only DRAFT and VALIDATED plans are returned (non-terminal states).
     * Authorization: only the PILOT role may call this method.
     *
     * @return list of eligible flight plans
     * @throws eapli.framework.infrastructure.authz.application.UnauthorizedException
     *         if the current user is not a Pilot
     */
    public List<FlightPlan> listFlightPlans() {
        authz.ensureAuthenticatedUserHasAnyOf(AlSafeRoles.PILOT);

        final List<FlightPlan> plans = new ArrayList<>();
        for (final FlightPlan p : flightPlanRepository.findAll()) {
            if (p.status() == FlightPlanStatus.DRAFT || p.status() == FlightPlanStatus.VALIDATED) {
                plans.add(p);
            }
        }
        return plans;
    }

    /**
     * Applies weather data (wind records) to the given flight plan.
     *
     * <p>The method looks up wind records matching the plan's departure area and date,
     * uses the {@link WeatherMatchingService} to assign a wind condition to each
     * flight segment, and persists the result.
     *
     * <p>If the plan was previously validated, the validation is voided (AC4) and the
     * plan reverts to DRAFT. The returned string explicitly mentions this (AC5).
     *
     * @param plan the flight plan to update; must not be {@code null}
     * @return a human-readable message describing the outcome
     * @throws eapli.framework.infrastructure.authz.application.UnauthorizedException
     *         if the current user is not a Pilot
     * @throws IllegalArgumentException if {@code plan} is {@code null} or if the plan's
     *         departure airport has no linked air control area
     */
    public String applyWeatherToFlightPlan(final FlightPlan plan) {
        authz.ensureAuthenticatedUserHasAnyOf(AlSafeRoles.PILOT);
        Preconditions.nonNull(plan, "A flight plan must be selected.");

        final var departureInfo = plan.legs().getFirst().departure();
        final var fullAirport = departureInfo.fullAirport();

        if (fullAirport == null) {
            return "Error: could not resolve the departure airport. No weather data applied.";
        }

        final AreaCode areaCode = fullAirport.areaCode();
        final LocalDateTime dateTime = departureInfo.dateTime();
        final Iterable<WindRecord> records =
                windRecordRepository.findByAcaCodeAndDate(areaCode.code(), LocalDate.from(dateTime));

        if (!records.iterator().hasNext()) {
            return "No available wind records for the plan's departure area ("
                    + areaCode.code() + ") on " + LocalDate.from(dateTime) + ".";
        }

        final List<WindRecord> recordList = new ArrayList<>();
        records.forEach(recordList::add);

        final Map<FlightSegment, WindCondition> updates = weatherMatchingService.match(plan, recordList);

        // Domain method: encapsulates the business rule of voiding previous validations (AC4).
        final boolean validationVoided = plan.applyWeatherData(updates);

        flightPlanRepository.save(plan);

        final StringBuilder message = new StringBuilder();
        message.append("Weather data successfully inserted: ")
               .append(updates.size())
               .append(" flight segment(s) updated.");

        if (validationVoided) {
            // AC5 – explicit feedback when the previous test result is voided.
            message.append("\nThe previous test result has been voided due to the new weather data.");
            message.append("\nThe flight plan has been reverted to DRAFT and must be re-tested.");
        }

        return message.toString();
    }
}
