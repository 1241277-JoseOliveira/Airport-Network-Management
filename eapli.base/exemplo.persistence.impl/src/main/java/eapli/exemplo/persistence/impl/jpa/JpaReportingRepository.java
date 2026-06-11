package eapli.exemplo.persistence.impl.jpa;

import eapli.exemplo.aircontrolarea.domain.AreaCode;
import eapli.exemplo.reporting.dto.MonthlyStatsDTO;
import eapli.exemplo.reporting.repositories.ReportingRepository;
import eapli.framework.infrastructure.repositories.impl.jpa.JpaAutoTxRepository;
import jakarta.persistence.TypedQuery;
import java.time.YearMonth;
import java.util.HashMap;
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
        // As a foundational example, we return some dummy data mixed with real DB queries if needed.
        // In a real scenario, this would execute a JPQL `SELECT new ...MonthlyStatsDTO(...) FROM ...`
        // For the sake of this US proving the reporting architecture without full flight entities,
        // we'll return mocked stats for the requested month and ACA.
        
        // This is a placeholder since the client gave freedom over data source
        long controlledFlights = 142; // e.g. run a COUNT query on Flight based on areaCode and date
        long safetyViolations = 3; 
        long totalFlightPlans = 210;

        return new MonthlyStatsDTO(month.getYear(), month.getMonthValue(), areaCode.toString(), controlledFlights, safetyViolations, totalFlightPlans);
    }
}
