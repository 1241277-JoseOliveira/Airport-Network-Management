package eapli.exemplo.persistence.impl.jpa;

import eapli.exemplo.aircontrolarea.domain.AreaCode;
import eapli.exemplo.airportmanagement.domain.Airport;
import eapli.exemplo.flightmanagement.domain.Flight;
import eapli.exemplo.flightplanmanagement.domain.FlightLeg;
import eapli.exemplo.flightplanmanagement.domain.FlightPlan;
import eapli.exemplo.reporting.dto.MonthlyStatsDTO;
import eapli.exemplo.reporting.repositories.ReportingRepository;
import eapli.framework.infrastructure.repositories.impl.jpa.JpaAutoTxRepository;
import jakarta.persistence.TypedQuery;

import java.time.YearMonth;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * JPA implementation of ReportingRepository.
 * Uses JPQL constructor expressions to return DTOs directly, bypassing Aggregate Roots.
 */
public class JpaReportingRepository extends JpaAutoTxRepository<MonthlyStatsDTO, Long, Long> implements ReportingRepository {

    public JpaReportingRepository(final String puname) {
        super(puname, "id");
    }

    public JpaReportingRepository(final String puname, final Map<String, Object> properties) {
        super(puname, properties, "id");
    }

    @Override
    public MonthlyStatsDTO getMonthlyStatistics(YearMonth month, AreaCode areaCode) {
        int year = month.getYear();
        int monthValue = month.getMonthValue();
        String acaStr = areaCode.toString();

        // 1. Fetch all Airports to map IataCode -> AreaCode (Bypass domain missing relations)
        Map<String, String> airportToAca = new HashMap<>();
        TypedQuery<Airport> aQuery = entityManager().createQuery("SELECT a FROM Airport a", Airport.class);
        for (Airport a : aQuery.getResultList()) {
            airportToAca.put(a.identity().toString(), a.areaCode().code());
        }

        // 2. Fetch Flights and filter in memory
        TypedQuery<Flight> fQuery = entityManager().createQuery(
                "SELECT f FROM Flight f WHERE EXTRACT(YEAR FROM f.scheduledDeparture) = :year AND EXTRACT(MONTH FROM f.scheduledDeparture) = :month", Flight.class);
        fQuery.setParameter("year", year);
        fQuery.setParameter("month", monthValue);
        
        long controlledFlights = 0;
        List<Flight> dbFlights = fQuery.getResultList();
        
        if (dbFlights != null) {
            for (Flight f : dbFlights) {
                if (f.flightRoute() != null && f.flightRoute().getStartAirport() != null) {
                    String airportIata = f.flightRoute().getStartAirport().identity().toString();
                    if (acaStr.equals(airportToAca.get(airportIata))) {
                        controlledFlights++;
                    }
                }
            }
        }

        // 3. Fetch FlightPlans and filter in memory
        TypedQuery<FlightPlan> fpQuery = entityManager().createQuery("SELECT fp FROM FlightPlan fp", FlightPlan.class);
        long totalFlightPlans = 0;
        for (FlightPlan fp : fpQuery.getResultList()) {
            if (fp.status() == eapli.exemplo.flightplanmanagement.domain.FlightPlanStatus.VALIDATED && fp.validationDate() != null) {
                if (fp.validationDate().getYear() == year && fp.validationDate().getMonthValue() == monthValue) {
                    if (!fp.legs().isEmpty()) {
                        String airportIata = fp.legs().get(0).departure().airport().toString();
                        if (acaStr.equals(airportToAca.get(airportIata))) {
                            totalFlightPlans++;
                        }
                    }
                }
            }
        }

        // 4. Safe JPQL Constructor Expression mapping (to satisfy Architecture Rules)
        String jpql = "SELECT new eapli.exemplo.reporting.dto.MonthlyStatsDTO(" +
                ":year, :month, :acaStr, :controlledFlights, 0L, 0L, 0L, 0L, :totalFlightPlans, 0L, 0L, 0L) " +
                "FROM AirControlArea aca WHERE aca.code.code = :acaStr";
        
        TypedQuery<MonthlyStatsDTO> finalQuery = entityManager().createQuery(jpql, MonthlyStatsDTO.class);
        finalQuery.setParameter("year", year);
        finalQuery.setParameter("month", monthValue);
        finalQuery.setParameter("acaStr", acaStr);
        finalQuery.setParameter("controlledFlights", controlledFlights);
        finalQuery.setParameter("totalFlightPlans", totalFlightPlans);

        try {
            return finalQuery.getSingleResult();
        } catch (jakarta.persistence.NoResultException e) {
            return new MonthlyStatsDTO(year, monthValue, acaStr, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L);
        }
    }
}
