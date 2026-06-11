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
            AirportRepository airportRepo = PersistenceContext.repositories().airports();
            AircraftModelRepository modelRepo = PersistenceContext.repositories().aircraftModels();
            AirTransportCompanyRepository companyRepo = PersistenceContext.repositories().companies();
            AircraftRepository aircraftRepo = PersistenceContext.repositories().aircrafts();
            FlightRepository flightRepo = PersistenceContext.repositories().flights();

            Airport opo = airportRepo.ofIdentity(new IataCode("OPO")).orElse(null);
            Airport lis = airportRepo.ofIdentity(new IataCode("LIS")).orElse(null);

            if (opo == null || lis == null) {
                LOGGER.warn("-> Missing airports for ReportingDataBootstrapper.");
                return false;
            }

            AircraftModel model = modelRepo.findAll().iterator().hasNext() ? modelRepo.findAll().iterator().next() : null;
            AirTransportCompany company = companyRepo.findAll().iterator().hasNext() ? companyRepo.findAll().iterator().next() : null;

            if (model == null || company == null) {
                LOGGER.warn("-> Missing Aircraft Model or Company for ReportingDataBootstrapper.");
                return false;
            }

            AircraftRegistration reg = new AircraftRegistration("CS-TQM");
            Aircraft aircraft;
            if (!aircraftRepo.containsOfIdentity(reg)) {
                aircraft = new Aircraft(reg, model, company, "CFM56-5B", 10, 20, 100, new CountryCode("PT"), OperationalStatus.ACTIVE);
                aircraftRepo.save(aircraft);
            } else {
                aircraft = aircraftRepo.ofIdentity(reg).get();
            }
            // Create detached Airports to avoid Hibernate transient entity serialization errors in the BLOB column
            Airport detachedOpo = new Airport(new IataCode("OPO"), opo.icaoCode(), opo.location(), opo.coordinates(), opo.elevation(), opo.areaCode());
            Airport detachedLis = new Airport(new IataCode("LIS"), lis.icaoCode(), lis.location(), lis.coordinates(), lis.elevation(), lis.areaCode());
            FlightRoute route = new FlightRoute(new RouteDesignator("TP12"), detachedOpo, detachedLis);            // Adding 3 test flights for May 2026
            Flight flight1 = new Flight(aircraft, route, LocalDateTime.of(2026, 5, 10, 10, 0));
            Flight flight2 = new Flight(aircraft, route, LocalDateTime.of(2026, 5, 15, 14, 0));
            Flight flight3 = new Flight(aircraft, route, LocalDateTime.of(2026, 5, 20, 8, 30));

            flightRepo.save(flight1);
            flightRepo.save(flight2);
            flightRepo.save(flight3);

            LOGGER.info("-> Bootstrap of 3 Flights for EUR01 in May 2026 completed successfully.");
            return true;
        } catch (Exception e) {
            LOGGER.warn("-> Error bootstrapping reporting data: {}", e.getMessage());
            return false;
        }
    }
}
