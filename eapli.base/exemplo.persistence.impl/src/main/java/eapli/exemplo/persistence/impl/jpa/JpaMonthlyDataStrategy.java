package eapli.exemplo.persistence.impl.jpa;

import eapli.exemplo.airportmanagement.domain.Airport;
import eapli.exemplo.airportmanagement.repositories.AirportRepository;
import eapli.exemplo.flightmanagement.domain.Flight;
import eapli.exemplo.flightmanagement.repositories.FlightRepository;
import eapli.exemplo.flightplanmanagement.domain.FlightLeg;
import eapli.exemplo.flightplanmanagement.domain.FlightPlan;
import eapli.exemplo.flightplanmanagement.repositories.FlightPlanRepository;
import eapli.exemplo.reporting.dto.MonthlyStatsDTO;
import eapli.exemplo.reporting.repositories.ReportDataStrategy;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class JpaMonthlyDataStrategy implements ReportDataStrategy<MonthlyStatsDTO> {

    private final AirportRepository airportRepo;
    private final FlightRepository flightRepo;
    private final FlightPlanRepository fpRepo;

    public JpaMonthlyDataStrategy(AirportRepository airportRepo, FlightRepository flightRepo, FlightPlanRepository fpRepo) {
        this.airportRepo = airportRepo;
        this.flightRepo = flightRepo;
        this.fpRepo = fpRepo;
    }

    @Override
    public MonthlyStatsDTO collectData(int year, int month, String areaCode) {
        // 1. Fetch all Airports to map IataCode -> AreaCode
        Map<String, String> airportToAca = new HashMap<>();
        for (Airport a : airportRepo.findAll()) {
            airportToAca.put(a.identity().toString(), a.areaCode().code());
        }

        long totalFlights = 0;
        long scheduledFlights = 0;
        long completedFlights = 0;
        long cancelledFlights = 0;
        long pendingFlights = 0;
        Set<String> distinctAircraftOperated = new HashSet<>();

        // 2. Fetch Flights and filter in memory
        for (Flight f : flightRepo.findAll()) {
            if (f.scheduledDeparture() != null && f.scheduledDeparture().getYear() == year && f.scheduledDeparture().getMonthValue() == month) {
                if (f.flightRoute() != null && f.flightRoute().getStartAirport() != null) {
                    String airportIata = f.flightRoute().getStartAirport().identity().toString();
                    if (areaCode.equals(airportToAca.get(airportIata))) {
                        totalFlights++;
                        String status = f.status() != null ? f.status().toString() : "";
                        if ("SCHEDULED".equals(status)) scheduledFlights++;
                        else if ("COMPLETED".equals(status)) completedFlights++;
                        else if ("CANCELLED".equals(status)) cancelledFlights++;
                        else if ("PENDING".equals(status)) pendingFlights++;
                        
                        if (f.aircraft() != null && f.aircraft().identity() != null) {
                            distinctAircraftOperated.add(f.aircraft().identity().toString());
                        }
                    }
                }
            }
        }

        // 3. Fetch FlightPlans and filter in memory
        long totalFlightPlans = 0;
        long draftFlightPlans = 0;
        long approvedFlightPlans = 0;
        
        for (FlightPlan fp : fpRepo.findAll()) {
            if (fp.legs() != null && !fp.legs().isEmpty()) {
                FlightLeg firstLeg = fp.legs().get(0);
                if (firstLeg.departure().dateTime().getYear() == year && firstLeg.departure().dateTime().getMonthValue() == month) {
                    String airportIata = firstLeg.departure().airport().toString();
                    if (areaCode.equals(airportToAca.get(airportIata))) {
                        totalFlightPlans++;
                        String status = fp.status() != null ? fp.status().toString() : "UNKNOWN";
                        if (status.contains("DRAFT")) {
                            draftFlightPlans++;
                        } else {
                            approvedFlightPlans++;
                        }
                    }
                }
            }
        }

        return new MonthlyStatsDTO(year, month, areaCode, totalFlights, scheduledFlights, completedFlights, cancelledFlights, pendingFlights,
                                   totalFlightPlans, draftFlightPlans, approvedFlightPlans, distinctAircraftOperated.size());
    }
}
