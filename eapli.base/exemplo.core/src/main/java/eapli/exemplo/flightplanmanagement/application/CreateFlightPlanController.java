package eapli.exemplo.flightplanmanagement.application;

import eapli.exemplo.airportmanagement.domain.Coordinates;
import eapli.exemplo.airportmanagement.domain.IataCode;
import eapli.exemplo.flightplanmanagement.domain.*;
import eapli.exemplo.aircraftmanagement.domain.AircraftRegistration;
import eapli.exemplo.flightplanmanagement.repositories.FlightPlanRepository;
import eapli.exemplo.infrastructure.persistence.PersistenceContext;
import eapli.exemplo.usermanagement.domain.AlSafeRoles;
import eapli.framework.application.UseCaseController;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import eapli.framework.infrastructure.authz.domain.model.Username;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@UseCaseController
public class CreateFlightPlanController {

    private final AuthorizationService authz = AuthzRegistry.authorizationService();
    private final FlightPlanRepository flightPlanRepository = PersistenceContext.repositories().flightPlans();

    private FlightPlanBuilder builder;
    private LocalDate globalDepartureDate;

    public void startFlightPlan(String flightDesignator, String flightType, String routeDesignator,
                                String departureAirport, String departureDate, String departureTime,
                                String arrivalAirport, String arrivalDate, String arrivalTime,
                                String aircraftRegistrationStr) {
        authz.ensureAuthenticatedUserHasAnyOf(AlSafeRoles.PILOT);
        
        Username pilot = authz.session().get().authenticatedUser().username();

        builder = new FlightPlanBuilder();
        builder.withFlightDesignator(new FlightDesignator(flightDesignator))
               .withFlightType(FlightType.valueOf(flightType.toUpperCase()))
               .withRoute(new RouteDesignator(routeDesignator))
               .withGlobalDeparture(new IataCode(departureAirport))
               .withGlobalArrival(new IataCode(arrivalAirport))
               .withAircraft(aircraftRegistrationStr != null && !aircraftRegistrationStr.isEmpty() ? new AircraftRegistration(aircraftRegistrationStr) : null)
               .withPilot(pilot);
               
        this.globalDepartureDate = LocalDate.parse(departureDate);
    }

    public void startLeg(int legNumber, String fromAirport, String toAirport,
                         String departureTime, String arrivalTime, double fuelAmountKg) {
        builder.startLeg(legNumber)
               .withLegDeparture(new IataCode(fromAirport), LocalDateTime.of(globalDepartureDate, LocalTime.parse(departureTime)))
               .withLegArrival(new IataCode(toAirport), LocalDateTime.of(globalDepartureDate, LocalTime.parse(arrivalTime)))
               .withLegFuel(new FuelLoad(fuelAmountKg));
    }

    public void addSegment(double startLat, double startLon, double endLat, double endLon,
                           int altitudeFeet, int widthFeet, int windDirection, double windSpeedKnots) {
        builder.startSegment()
               .withSegmentStart(new Coordinates(startLat, startLon))
               .withSegmentEnd(new Coordinates(endLat, endLon))
               .addAltitudeSlot(new AltitudeSlot(altitudeFeet, widthFeet))
               .withSegmentWind(new WindCondition(windDirection, windSpeedKnots))
               .endSegment();
    }

    public void addFlightProfile(double climbSpeedKnots, double climbAltitudeMetres,
                                 double cruiseSpeedKnots,
                                 double descendSpeedKnots, double descendAltitudeMetres) {
                                 
        FlightPhaseProfile climb = new FlightPhaseProfile("Climb", new PhaseSpeed(climbSpeedKnots), new PhaseAltitude(climbAltitudeMetres));
        FlightPhaseProfile cruise = new FlightPhaseProfile("Cruise", new PhaseSpeed(cruiseSpeedKnots), null);
        FlightPhaseProfile descend = new FlightPhaseProfile("Descend", new PhaseSpeed(descendSpeedKnots), new PhaseAltitude(descendAltitudeMetres));
        
        builder.withCurrentLegProfile(new FlightProfile(climb, cruise, descend));
    }

    public void endLeg() {
        builder.endLeg();
    }

    public FlightPlan build() {
        if (builder.getFlightDesignator() != null) {
            final String designatorValue = builder.getFlightDesignator().value();
            boolean exists = false;
            for (FlightPlan existing : flightPlanRepository.findAll()) {
                if (existing.flightDesignator().value().equalsIgnoreCase(designatorValue)) {
                    exists = true;
                    break;
                }
            }
            if (exists) {
                throw new IllegalArgumentException(
                        "[Error] Flight designator '" + designatorValue + "' already exists in the system.");
            }
        }
        FlightPlan flightPlan = builder.build();
        return flightPlanRepository.save(flightPlan);
    }
}
