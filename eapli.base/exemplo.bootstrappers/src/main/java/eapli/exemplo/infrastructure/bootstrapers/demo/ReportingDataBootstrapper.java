package eapli.exemplo.infrastructure.bootstrapers.demo;

import eapli.exemplo.aircraftmanagement.domain.*;
import eapli.exemplo.aircraftmanagement.repositories.AircraftModelRepository;
import eapli.exemplo.aircraftmanagement.repositories.AircraftRepository;
import eapli.exemplo.airportmanagement.domain.Airport;
import eapli.exemplo.airportmanagement.domain.CountryCode;
import eapli.exemplo.airportmanagement.domain.IataCode;
import eapli.exemplo.airportmanagement.repositories.AirportRepository;
import eapli.exemplo.companymanagement.domain.AirTransportCompany;
import eapli.exemplo.companymanagement.repositories.AirTransportCompanyRepository;
import eapli.exemplo.flightmanagement.domain.Flight;
import eapli.exemplo.flightmanagement.domain.FlightStatus;
import eapli.exemplo.flightmanagement.repositories.FlightRepository;
import eapli.exemplo.flightplanmanagement.domain.FlightRoute;
import eapli.exemplo.flightplanmanagement.domain.RouteDesignator;
import eapli.exemplo.infrastructure.persistence.PersistenceContext;
import eapli.framework.actions.Action;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;

public class ReportingDataBootstrapper implements Action {
    private static final Logger LOGGER = LoggerFactory.getLogger(ReportingDataBootstrapper.class);

    @Override
    public boolean execute() {
        try {
            final AirportRepository            airportRepo  = PersistenceContext.repositories().airports();
            final AircraftModelRepository      modelRepo    = PersistenceContext.repositories().aircraftModels();
            final AirTransportCompanyRepository companyRepo = PersistenceContext.repositories().companies();
            final AircraftRepository           aircraftRepo = PersistenceContext.repositories().aircrafts();
            final FlightRepository             flightRepo   = PersistenceContext.repositories().flights();

            // --- Resolve aircraft models ---
            AircraftModel modelA320 = findModel(modelRepo, "A320-200");
            AircraftModel modelA330 = findModel(modelRepo, "A330-300");
            AircraftModel model777  = findModel(modelRepo, "B777-300");

            if (modelA320 == null || modelA330 == null || model777 == null) {
                LOGGER.warn("-> Missing aircraft models. Skipping ReportingDataBootstrapper.");
                return false;
            }

            // --- Resolve companies ---
            AirTransportCompany tap = findCompany(companyRepo, "TP");
            AirTransportCompany lh  = findCompany(companyRepo, "LH");
            AirTransportCompany ba  = findCompany(companyRepo, "BA");
            AirTransportCompany af  = findCompany(companyRepo, "AF");
            AirTransportCompany ux  = findCompany(companyRepo, "UX");
            AirTransportCompany fr  = findCompany(companyRepo, "FR");

            // ====================================================
            // AIRCRAFT
            // ====================================================

            // TAP fleet
            Aircraft csTqm = ensureAircraft(aircraftRepo, "CS-TQM", modelA320, tap, "CFM56-5B",
                     8, 24, 130, "PT", OperationalStatus.ACTIVE);  // 8+24+130=162 <= 180 ✓
            Aircraft csToa = ensureAircraft(aircraftRepo, "CS-TOA", modelA330, tap, "Trent 700",
                    20, 50, 210, "PT", OperationalStatus.ACTIVE);  // 20+50+210=280 <= 300 ✓
            Aircraft csTpa = ensureAircraft(aircraftRepo, "CS-TPA", modelA320, tap, "CFM56-5B",
                     8, 24, 130, "PT", OperationalStatus.ACTIVE);  // 162 <= 180 ✓
            ensureAircraft(aircraftRepo, "CS-OLD", modelA320, tap, "CFM56-5B",
                     0,  0, 150, "PT", OperationalStatus.RETIRED); // 150 <= 180 ✓ (RETIRED)

            // Lufthansa fleet
            Aircraft dAiby = ensureAircraft(aircraftRepo, "D-AIBY", modelA320, lh, "CFM56-5B",
                     8, 24, 130, "DE", OperationalStatus.ACTIVE);  // 162 <= 180 ✓
            Aircraft dAihk = lh != null ? ensureAircraft(aircraftRepo, "D-AIHK", model777, lh, "GE90-115B",
                    14, 48, 304, "DE", OperationalStatus.ACTIVE) : null; // 14+48+304=366 <= 396 ✓

            // British Airways fleet
            Aircraft gEuua = ensureAircraft(aircraftRepo, "G-EUUA", modelA320, ba, "CFM56-5B",
                     8, 24, 130, "GB", OperationalStatus.ACTIVE);  // 162 <= 180 ✓

            // Air France fleet
            Aircraft fGzcp = af != null ? ensureAircraft(aircraftRepo, "F-GZCP", modelA330, af, "Trent 700",
                    30, 60, 200, "FR", OperationalStatus.ACTIVE) : null; // 30+60+200=290 <= 300 ✓

            // Air Europa fleet
            Aircraft ecMel = ux != null ? ensureAircraft(aircraftRepo, "EC-MEL", modelA320, ux, "CFM56-5B",
                     0, 24, 150, "ES", OperationalStatus.ACTIVE) : null; // 174 <= 180 ✓

            // Ryanair fleet
            Aircraft eiDlk = fr != null ? ensureAircraft(aircraftRepo, "EI-DLK", modelA320, fr, "CFM56-5B",
                     0,  0, 180, "IE", OperationalStatus.ACTIVE) : null; // 180 <= 180 ✓

            // ====================================================
            // AIRPORTS (fetch for Flight routes)
            // ====================================================
            Airport opo = fetchAirport(airportRepo, "OPO");
            Airport lis = fetchAirport(airportRepo, "LIS");
            Airport fra = fetchAirport(airportRepo, "FRA");
            Airport lhr = fetchAirport(airportRepo, "LHR");
            Airport mad = fetchAirport(airportRepo, "MAD");

            if (opo == null || lis == null) {
                LOGGER.warn("-> Missing OPO/LIS airports for Flights. Skipping Flight creation.");
                return true; // aircraft already created above
            }

            // ====================================================
            // FLIGHTS
            // ====================================================

            // TAP: OPO -> LIS (3 flights — original)
            if (csTqm != null) {
                FlightRoute routeTp12 = buildRoute("TP12", opo, lis);
                ensureFlight(flightRepo, csTqm, routeTp12, LocalDateTime.of(2026, 6, 1, 10, 0), FlightStatus.COMPLETED);
                ensureFlight(flightRepo, csTqm, routeTp12, LocalDateTime.of(2026, 6, 2, 14, 0), FlightStatus.CANCELLED);
                ensureFlight(flightRepo, csTqm, routeTp12, LocalDateTime.of(2026, 6, 3, 8, 30), FlightStatus.COMPLETED);
                ensureFlight(flightRepo, csTqm, routeTp12, LocalDateTime.of(2026, 6, 25, 8, 30), FlightStatus.SCHEDULED);
            }

            // TAP: OPO -> LIS with A330
            if (csToa != null) {
                FlightRoute routeTp13 = buildRoute("TP13", opo, lis);
                ensureFlight(flightRepo, csToa, routeTp13, LocalDateTime.of(2026, 6, 5, 9, 0), FlightStatus.COMPLETED);
                ensureFlight(flightRepo, csToa, routeTp13, LocalDateTime.of(2026, 6, 10, 16, 0), FlightStatus.PENDING);
                ensureFlight(flightRepo, csToa, routeTp13, LocalDateTime.of(2026, 6, 15, 16, 0), FlightStatus.SCHEDULED);
            }

            // Lufthansa: FRA -> LIS
            if (dAiby != null && fra != null) {
                Airport fraDetached = new Airport(fra.identity(), fra.icaoCode(), fra.location(),
                        fra.coordinates(), fra.elevation(), fra.areaCode());
                Airport lisDetached = new Airport(lis.identity(), lis.icaoCode(), lis.location(),
                        lis.coordinates(), lis.elevation(), lis.areaCode());
                FlightRoute routeLh01 = buildRoute("LH01", fraDetached, lisDetached);
                ensureFlight(flightRepo, dAiby, routeLh01, LocalDateTime.of(2026, 6, 15, 6, 0), FlightStatus.COMPLETED);
                ensureFlight(flightRepo, dAiby, routeLh01, LocalDateTime.of(2026, 6, 22, 6, 0), FlightStatus.PENDING);
                ensureFlight(flightRepo, dAiby, routeLh01, LocalDateTime.of(2026, 6, 26, 6, 0), FlightStatus.SCHEDULED);
            }

            // British Airways: LHR -> LIS
            if (gEuua != null && lhr != null) {
                Airport lhrDetached = new Airport(lhr.identity(), lhr.icaoCode(), lhr.location(),
                        lhr.coordinates(), lhr.elevation(), lhr.areaCode());
                Airport lisDetached = new Airport(lis.identity(), lis.icaoCode(), lis.location(),
                        lis.coordinates(), lis.elevation(), lis.areaCode());
                FlightRoute routeBa01 = buildRoute("BA01", lhrDetached, lisDetached);
                ensureFlight(flightRepo, gEuua, routeBa01, LocalDateTime.of(2026, 6, 20, 7, 0), FlightStatus.COMPLETED);
                ensureFlight(flightRepo, gEuua, routeBa01, LocalDateTime.of(2026, 6, 28, 7, 0), FlightStatus.CANCELLED);
            }

            // TAP: OPO -> MAD
            if (csTpa != null && mad != null) {
                Airport opoD = new Airport(opo.identity(), opo.icaoCode(), opo.location(), opo.coordinates(), opo.elevation(), opo.areaCode());
                Airport madD = new Airport(mad.identity(), mad.icaoCode(), mad.location(), mad.coordinates(), mad.elevation(), mad.areaCode());
                FlightRoute routeTp21 = buildRoute("TP21", opoD, madD);
                ensureFlight(flightRepo, csTpa, routeTp21, LocalDateTime.of(2026, 6, 1, 10, 30), FlightStatus.COMPLETED);
                ensureFlight(flightRepo, csTpa, routeTp21, LocalDateTime.of(2026, 6, 8, 10, 30), FlightStatus.COMPLETED);
                ensureFlight(flightRepo, csTpa, routeTp21, LocalDateTime.of(2026, 6, 20, 10, 30), FlightStatus.SCHEDULED);
            }

            LOGGER.info("-> ReportingDataBootstrapper completed successfully.");
            return true;
        } catch (Exception e) {
            LOGGER.warn("-> Error in ReportingDataBootstrapper: {}", e.getMessage());
            return false;
        }
    }

    // ---- Helpers ----

    private AircraftModel findModel(AircraftModelRepository repo, String name) {
        for (AircraftModel m : repo.findAll()) {
            if (m.modelName().equals(name)) return m;
        }
        return null;
    }

    private AirTransportCompany findCompany(AirTransportCompanyRepository repo, String iata) {
        for (AirTransportCompany c : repo.findAll()) {
            if (c.identity().toString().equals(iata)) return c;
        }
        return null;
    }

    private Airport fetchAirport(AirportRepository repo, String iata) {
        return repo.ofIdentity(new IataCode(iata)).orElse(null);
    }

    private FlightRoute buildRoute(String designator, Airport from, Airport to) {
        return new FlightRoute(new RouteDesignator(designator), from, to);
    }

    private Aircraft ensureAircraft(AircraftRepository repo,
                                     String regStr,
                                     AircraftModel model, AirTransportCompany company,
                                     String engine,
                                     int first, int business, int economy,
                                     String countryCode, OperationalStatus status) {
        if (model == null || company == null) {
            LOGGER.warn("-> Skipping aircraft '{}': model or company is null.", regStr);
            return null;
        }
        final AircraftRegistration reg = new AircraftRegistration(regStr);
        if (!repo.containsOfIdentity(reg)) {
            try {
                final Aircraft ac = new Aircraft(reg, model, company, engine,
                        first, business, economy, new CountryCode(countryCode), status);
                repo.save(ac);
                LOGGER.info("-> Aircraft '{}' registered ({}).", regStr, status);
                return ac;
            } catch (Exception e) {
                LOGGER.warn("-> Aircraft '{}' error: {}", regStr, e.getMessage());
                return null;
            }
        } else {
            LOGGER.info("-> Aircraft '{}' already exists, fetching.", regStr);
            return repo.ofIdentity(reg).orElse(null);
        }
    }

    private void ensureFlight(FlightRepository repo, Aircraft aircraft,
                               FlightRoute route, LocalDateTime departure, FlightStatus status) {
        try {
            Flight flight = new Flight(aircraft, route, departure);
            if (status != null) {
                flight.changeStatus(status);
            }
            repo.save(flight);
            LOGGER.info("-> Flight {} {} registered.", route, departure);
        } catch (Exception e) {
            LOGGER.warn("-> Flight skipped: {}", e.getMessage());
        }
    }
}
