package eapli.exemplo.infrastructure.bootstrapers.demo;

import eapli.exemplo.aircraftmanagement.domain.AircraftRegistration;
import eapli.exemplo.airportmanagement.domain.Coordinates;
import eapli.exemplo.airportmanagement.domain.IataCode;
import eapli.exemplo.flightplanmanagement.domain.*;
import eapli.exemplo.flightplanmanagement.repositories.FlightPlanRepository;
import eapli.exemplo.infrastructure.persistence.PersistenceContext;
import eapli.framework.actions.Action;
import eapli.framework.infrastructure.authz.domain.model.Username;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;

/**
 * Bootstrapper for demo FlightPlans.
 * Uses FlightPlanBuilder directly (no ANTLR) so no auth check is needed.
 * MUST run AFTER AirportBootstrapper and ReportingDataBootstrapper.
 */
public class FlightPlanBootstrapper implements Action {
    private static final Logger LOGGER = LoggerFactory.getLogger(FlightPlanBootstrapper.class);

    @Override
    public boolean execute() {
        final FlightPlanRepository repo = PersistenceContext.repositories().flightPlans();

        buildFP1_TP101(repo);
        buildFP2_TP202(repo);
        buildFP3_LH303(repo);
        buildFP4_TP404(repo);
        buildFP5_BA505(repo);
        buildFP6_TP606(repo);
        buildFP7_TP707(repo);
        buildFP8_BA808(repo);
        buildFP9_LH909(repo);

        return true;
    }

    /** TP101: OPO -> LIS — 1 leg, 2 segments, pilot1, CS-TQM */
    private void buildFP1_TP101(FlightPlanRepository repo) {
        if (exists(repo, "TP101")) return;
        try {
            FlightPlanBuilder b = new FlightPlanBuilder()
                    .withFlightDesignator(new FlightDesignator("TP101"))
                    .withFlightType(FlightType.REGULAR)
                    .withRoute(new RouteDesignator("TP01"))
                    .withGlobalDeparture(new IataCode("OPO"))
                    .withGlobalArrival(new IataCode("LIS"))
                    .withAircraft(new AircraftRegistration("CS-TQM"))
                    .withPilot(Username.valueOf("pilot1"));

            b.startLeg(1);
            b.withLegDeparture(new IataCode("OPO"), LocalDateTime.of(2025, 12, 1, 8, 30));
            b.withLegArrival(  new IataCode("LIS"), LocalDateTime.of(2025, 12, 1, 9, 45));
            b.withLegFuel(new FuelLoad(18000.0));
            b.withCurrentLegProfile(profile(210.0, 3000.0, 460.0, 140.0, 0.0));

            b.startSegment()
             .withSegmentStart(new Coordinates(41.2370, -8.6700))
             .withSegmentEnd(  new Coordinates(40.4000, -8.3000))
             .addAltitudeSlot(new AltitudeSlot(10000, 5000))
             .withSegmentWind(new WindCondition(270, 15.0))
             .endSegment();

            b.startSegment()
             .withSegmentStart(new Coordinates(40.4000, -8.3000))
             .withSegmentEnd(  new Coordinates(38.7742, -9.1342))
             .addAltitudeSlot(new AltitudeSlot(10000, 5000))
             .withSegmentWind(new WindCondition(260, 10.0))
             .endSegment();

            b.endLeg();
            repo.save(b.build());
            LOGGER.info("-> FlightPlan TP101 bootstrapped.");
        } catch (Exception e) {
            LOGGER.warn("-> FlightPlan TP101 error: {}", e.getMessage());
        }
    }

    /** TP202: OPO -> LIS -> FAO — 2 legs, pilot1, CS-TOA */
    private void buildFP2_TP202(FlightPlanRepository repo) {
        if (exists(repo, "TP202")) return;
        try {
            FlightPlanBuilder b = new FlightPlanBuilder()
                    .withFlightDesignator(new FlightDesignator("TP202"))
                    .withFlightType(FlightType.REGULAR)
                    .withRoute(new RouteDesignator("TP02"))
                    .withGlobalDeparture(new IataCode("OPO"))
                    .withGlobalArrival(new IataCode("FAO"))
                    .withAircraft(new AircraftRegistration("CS-TOA"))
                    .withPilot(Username.valueOf("pilot1"));

            // LEG 1: OPO -> LIS
            b.startLeg(1);
            b.withLegDeparture(new IataCode("OPO"), LocalDateTime.of(2025, 12, 2, 10, 0));
            b.withLegArrival(  new IataCode("LIS"), LocalDateTime.of(2025, 12, 2, 11, 30));
            b.withLegFuel(new FuelLoad(20000.0));
            b.withCurrentLegProfile(profile(220.0, 3200.0, 470.0, 145.0, 0.0));

            b.startSegment()
             .withSegmentStart(new Coordinates(41.2370, -8.6700))
             .withSegmentEnd(  new Coordinates(38.7742, -9.1342))
             .addAltitudeSlot(new AltitudeSlot(12000, 5000))
             .withSegmentWind(new WindCondition(180, 8.0))
             .endSegment();

            b.endLeg();

            // LEG 2: LIS -> FAO  (DEP 12:30 > ARR Leg1 11:30 ✓; LIS==LIS ✓)
            b.startLeg(2);
            b.withLegDeparture(new IataCode("LIS"), LocalDateTime.of(2025, 12, 2, 12, 30));
            b.withLegArrival(  new IataCode("FAO"), LocalDateTime.of(2025, 12, 2, 13, 15));
            b.withLegFuel(new FuelLoad(10000.0));

            b.startSegment()
             .withSegmentStart(new Coordinates(38.7742, -9.1342))
             .withSegmentEnd(  new Coordinates(37.0144, -7.9659))
             .addAltitudeSlot(new AltitudeSlot(8000, 4000))
             .withSegmentWind(new WindCondition(90, 12.0))
             .endSegment();

            b.endLeg();
            repo.save(b.build());
            LOGGER.info("-> FlightPlan TP202 bootstrapped.");
        } catch (Exception e) {
            LOGGER.warn("-> FlightPlan TP202 error: {}", e.getMessage());
        }
    }

    /** LH303: FRA -> LIS — 1 leg, 2 segments, pilot2, D-AIBY */
    private void buildFP3_LH303(FlightPlanRepository repo) {
        if (exists(repo, "LH303")) return;
        try {
            FlightPlanBuilder b = new FlightPlanBuilder()
                    .withFlightDesignator(new FlightDesignator("LH303"))
                    .withFlightType(FlightType.REGULAR)
                    .withRoute(new RouteDesignator("LH01"))
                    .withGlobalDeparture(new IataCode("FRA"))
                    .withGlobalArrival(new IataCode("LIS"))
                    .withAircraft(new AircraftRegistration("D-AIBY"))
                    .withPilot(Username.valueOf("pilot2"));

            b.startLeg(1);
            b.withLegDeparture(new IataCode("FRA"), LocalDateTime.of(2025, 12, 3, 6, 0));
            b.withLegArrival(  new IataCode("LIS"), LocalDateTime.of(2025, 12, 3, 8, 30));
            b.withLegFuel(new FuelLoad(22000.0));
            b.withCurrentLegProfile(profile(230.0, 3500.0, 480.0, 150.0, 0.0));

            b.startSegment()
             .withSegmentStart(new Coordinates(50.0379,  8.5622))
             .withSegmentEnd(  new Coordinates(44.0000, -2.0000))
             .addAltitudeSlot(new AltitudeSlot(35000, 5000))
             .withSegmentWind(new WindCondition(270, 20.0))
             .endSegment();

            b.startSegment()
             .withSegmentStart(new Coordinates(44.0000, -2.0000))
             .withSegmentEnd(  new Coordinates(38.7742, -9.1342))
             .addAltitudeSlot(new AltitudeSlot(35000, 5000))
             .withSegmentWind(new WindCondition(260, 25.0))
             .endSegment();

            b.endLeg();
            repo.save(b.build());
            LOGGER.info("-> FlightPlan LH303 bootstrapped.");
        } catch (Exception e) {
            LOGGER.warn("-> FlightPlan LH303 error: {}", e.getMessage());
        }
    }

    /** TP404: LIS -> MAD — 1 leg, 1 segment, pilot1, CS-TPA */
    private void buildFP4_TP404(FlightPlanRepository repo) {
        if (exists(repo, "TP404")) return;
        try {
            FlightPlanBuilder b = new FlightPlanBuilder()
                    .withFlightDesignator(new FlightDesignator("TP404"))
                    .withFlightType(FlightType.REGULAR)
                    .withRoute(new RouteDesignator("TP03"))
                    .withGlobalDeparture(new IataCode("LIS"))
                    .withGlobalArrival(new IataCode("MAD"))
                    .withAircraft(new AircraftRegistration("CS-TPA"))
                    .withPilot(Username.valueOf("pilot1"));

            b.startLeg(1);
            b.withLegDeparture(new IataCode("LIS"), LocalDateTime.of(2025, 12, 4, 14, 0));
            b.withLegArrival(  new IataCode("MAD"), LocalDateTime.of(2025, 12, 4, 15, 30));
            b.withLegFuel(new FuelLoad(14000.0));
            b.withCurrentLegProfile(profile(200.0, 2500.0, 440.0, 135.0, 0.0));

            b.startSegment()
             .withSegmentStart(new Coordinates(38.7742, -9.1342))
             .withSegmentEnd(  new Coordinates(40.4800, -3.5600))
             .addAltitudeSlot(new AltitudeSlot(15000, 5000))
             .withSegmentWind(new WindCondition(90, 18.0))
             .endSegment();

            b.endLeg();
            repo.save(b.build());
            LOGGER.info("-> FlightPlan TP404 bootstrapped.");
        } catch (Exception e) {
            LOGGER.warn("-> FlightPlan TP404 error: {}", e.getMessage());
        }
    }

    /** BA505: LHR -> LIS — 1 leg, 2 segments, pilot3, G-EUUA */
    private void buildFP5_BA505(FlightPlanRepository repo) {
        if (exists(repo, "BA505")) return;
        try {
            FlightPlanBuilder b = new FlightPlanBuilder()
                    .withFlightDesignator(new FlightDesignator("BA505"))
                    .withFlightType(FlightType.REGULAR)
                    .withRoute(new RouteDesignator("BA01"))
                    .withGlobalDeparture(new IataCode("LHR"))
                    .withGlobalArrival(new IataCode("LIS"))
                    .withAircraft(new AircraftRegistration("G-EUUA"))
                    .withPilot(Username.valueOf("pilot3"));

            b.startLeg(1);
            b.withLegDeparture(new IataCode("LHR"), LocalDateTime.of(2025, 12, 5, 7, 0));
            b.withLegArrival(  new IataCode("LIS"), LocalDateTime.of(2025, 12, 5, 9, 30));
            b.withLegFuel(new FuelLoad(19000.0));
            b.withCurrentLegProfile(profile(220.0, 3500.0, 480.0, 145.0, 0.0));

            b.startSegment()
             .withSegmentStart(new Coordinates(51.4700,  -0.4543))
             .withSegmentEnd(  new Coordinates(45.0000,  -6.0000))
             .addAltitudeSlot(new AltitudeSlot(37000, 5000))
             .withSegmentWind(new WindCondition(270, 30.0))
             .endSegment();

            b.startSegment()
             .withSegmentStart(new Coordinates(45.0000, -6.0000))
             .withSegmentEnd(  new Coordinates(38.7742, -9.1342))
             .addAltitudeSlot(new AltitudeSlot(37000, 5000))
             .withSegmentWind(new WindCondition(260, 22.0))
             .endSegment();

            b.endLeg();
            repo.save(b.build());
            LOGGER.info("-> FlightPlan BA505 bootstrapped.");
        } catch (Exception e) {
            LOGGER.warn("-> FlightPlan BA505 error: {}", e.getMessage());
        }
    }

    /** TP606: OPO -> MAD — 1 leg, 1 segment, pilot1, CS-TQM */
    private void buildFP6_TP606(FlightPlanRepository repo) {
        if (exists(repo, "TP606")) return;
        try {
            FlightPlanBuilder b = new FlightPlanBuilder()
                    .withFlightDesignator(new FlightDesignator("TP606"))
                    .withFlightType(FlightType.REGULAR)
                    .withRoute(new RouteDesignator("TP04"))
                    .withGlobalDeparture(new IataCode("OPO"))
                    .withGlobalArrival(new IataCode("MAD"))
                    .withAircraft(new AircraftRegistration("CS-TQM"))
                    .withPilot(Username.valueOf("pilot1"));

            b.startLeg(1);
            b.withLegDeparture(new IataCode("OPO"), LocalDateTime.of(2025, 12, 6, 9, 0));
            b.withLegArrival(  new IataCode("MAD"), LocalDateTime.of(2025, 12, 6, 10, 30));
            b.withLegFuel(new FuelLoad(16000.0));
            b.withCurrentLegProfile(profile(200.0, 2500.0, 440.0, 135.0, 0.0));

            b.startSegment()
             .withSegmentStart(new Coordinates(41.2481, -8.6813))
             .withSegmentEnd(  new Coordinates(40.4800, -3.5600))
             .addAltitudeSlot(new AltitudeSlot(12000, 5000))
             .withSegmentWind(new WindCondition(180, 10.0))
             .endSegment();

            b.endLeg();
            repo.save(b.build());
            LOGGER.info("-> FlightPlan TP606 bootstrapped.");
        } catch (Exception e) {
            LOGGER.warn("-> FlightPlan TP606 error: {}", e.getMessage());
        }
    }

    /** TP707: LIS -> FAO -> OPO — 2 legs, pilot1, CS-TOA */
    private void buildFP7_TP707(FlightPlanRepository repo) {
        if (exists(repo, "TP707")) return;
        try {
            FlightPlanBuilder b = new FlightPlanBuilder()
                    .withFlightDesignator(new FlightDesignator("TP707"))
                    .withFlightType(FlightType.REGULAR)
                    .withRoute(new RouteDesignator("TP05"))
                    .withGlobalDeparture(new IataCode("LIS"))
                    .withGlobalArrival(new IataCode("OPO"))
                    .withAircraft(new AircraftRegistration("CS-TOA"))
                    .withPilot(Username.valueOf("pilot1"));

            b.startLeg(1);
            b.withLegDeparture(new IataCode("LIS"), LocalDateTime.of(2025, 12, 7, 8, 0));
            b.withLegArrival(  new IataCode("FAO"), LocalDateTime.of(2025, 12, 7, 8, 45));
            b.withLegFuel(new FuelLoad(12000.0));
            b.startSegment()
             .withSegmentStart(new Coordinates(38.7742, -9.1342))
             .withSegmentEnd(  new Coordinates(37.0144, -7.9659))
             .addAltitudeSlot(new AltitudeSlot(8000, 4000))
             .withSegmentWind(new WindCondition(90, 10.0))
             .endSegment();
            b.endLeg();

            b.startLeg(2);
            b.withLegDeparture(new IataCode("FAO"), LocalDateTime.of(2025, 12, 7, 9, 30));
            b.withLegArrival(  new IataCode("OPO"), LocalDateTime.of(2025, 12, 7, 10, 45));
            b.withLegFuel(new FuelLoad(15000.0));
            b.startSegment()
             .withSegmentStart(new Coordinates(37.0144, -7.9659))
             .withSegmentEnd(  new Coordinates(41.2370, -8.6700))
             .addAltitudeSlot(new AltitudeSlot(15000, 5000))
             .withSegmentWind(new WindCondition(180, 15.0))
             .endSegment();
            b.endLeg();

            repo.save(b.build());
            LOGGER.info("-> FlightPlan TP707 bootstrapped.");
        } catch (Exception e) {
            LOGGER.warn("-> FlightPlan TP707 error: {}", e.getMessage());
        }
    }

    /** BA808: LIS -> LHR — 1 leg, pilot3, G-EUUA */
    private void buildFP8_BA808(FlightPlanRepository repo) {
        if (exists(repo, "BA808")) return;
        try {
            FlightPlanBuilder b = new FlightPlanBuilder()
                    .withFlightDesignator(new FlightDesignator("BA808"))
                    .withFlightType(FlightType.REGULAR)
                    .withRoute(new RouteDesignator("BA02"))
                    .withGlobalDeparture(new IataCode("LIS"))
                    .withGlobalArrival(new IataCode("LHR"))
                    .withAircraft(new AircraftRegistration("G-EUUA"))
                    .withPilot(Username.valueOf("pilot3"));

            b.startLeg(1);
            b.withLegDeparture(new IataCode("LIS"), LocalDateTime.of(2025, 12, 8, 14, 0));
            b.withLegArrival(  new IataCode("LHR"), LocalDateTime.of(2025, 12, 8, 16, 30));
            b.withLegFuel(new FuelLoad(20000.0));
            b.startSegment()
             .withSegmentStart(new Coordinates(38.7742, -9.1342))
             .withSegmentEnd(  new Coordinates(51.4700, -0.4543))
             .addAltitudeSlot(new AltitudeSlot(36000, 5000))
             .withSegmentWind(new WindCondition(250, 25.0))
             .endSegment();
            b.endLeg();

            repo.save(b.build());
            LOGGER.info("-> FlightPlan BA808 bootstrapped.");
        } catch (Exception e) {
            LOGGER.warn("-> FlightPlan BA808 error: {}", e.getMessage());
        }
    }

    /** LH909: OPO -> FRA — 1 leg, pilot2, D-AIBY */
    private void buildFP9_LH909(FlightPlanRepository repo) {
        if (exists(repo, "LH909")) return;
        try {
            FlightPlanBuilder b = new FlightPlanBuilder()
                    .withFlightDesignator(new FlightDesignator("LH909"))
                    .withFlightType(FlightType.REGULAR)
                    .withRoute(new RouteDesignator("LH02"))
                    .withGlobalDeparture(new IataCode("OPO"))
                    .withGlobalArrival(new IataCode("FRA"))
                    .withAircraft(new AircraftRegistration("D-AIBY"))
                    .withPilot(Username.valueOf("pilot2"));

            b.startLeg(1);
            b.withLegDeparture(new IataCode("OPO"), LocalDateTime.of(2025, 12, 9, 10, 0));
            b.withLegArrival(  new IataCode("FRA"), LocalDateTime.of(2025, 12, 9, 13, 30));
            b.withLegFuel(new FuelLoad(21000.0));
            b.startSegment()
             .withSegmentStart(new Coordinates(41.2370, -8.6700))
             .withSegmentEnd(  new Coordinates(50.0379, 8.5622))
             .addAltitudeSlot(new AltitudeSlot(34000, 5000))
             .withSegmentWind(new WindCondition(280, 20.0))
             .endSegment();
            b.endLeg();

            repo.save(b.build());
            LOGGER.info("-> FlightPlan LH909 bootstrapped.");
        } catch (Exception e) {
            LOGGER.warn("-> FlightPlan LH909 error: {}", e.getMessage());
        }
    }

    // ---- Helpers ----

    /** True if a FlightPlan with this designator already exists in the repository. */
    private boolean exists(FlightPlanRepository repo, String designator) {
        for (FlightPlan fp : repo.findAll()) {
            if (fp.flightDesignator().value().equalsIgnoreCase(designator)) {
                LOGGER.info("-> FlightPlan '{}' already exists, skipping.", designator);
                return true;
            }
        }
        return false;
    }

    /** Builds a FlightProfile (Climb / Cruise / Descend). Cruise altitude is null (optional). */
    private FlightProfile profile(double climbKt, double climbM,
                                   double cruiseKt,
                                   double descendKt, double descendM) {
        FlightPhaseProfile climb   = new FlightPhaseProfile("Climb",   new PhaseSpeed(climbKt),   new PhaseAltitude(climbM));
        FlightPhaseProfile cruise  = new FlightPhaseProfile("Cruise",  new PhaseSpeed(cruiseKt),  null);
        FlightPhaseProfile descend = new FlightPhaseProfile("Descend", new PhaseSpeed(descendKt), new PhaseAltitude(descendM));
        return new FlightProfile(climb, cruise, descend);
    }
}
