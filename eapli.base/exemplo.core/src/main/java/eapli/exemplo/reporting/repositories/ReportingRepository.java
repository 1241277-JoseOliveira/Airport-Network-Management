package eapli.exemplo.reporting.repositories;

import eapli.exemplo.aircontrolarea.domain.AreaCode;
import eapli.exemplo.reporting.dto.MonthlyStatsDTO;
import java.time.YearMonth;

/**
 * Repository interface strictly for querying/reporting.
 * Does not return domain entities, only DTOs.
 */
public interface ReportingRepository {

    /**
     * Gets monthly statistics for a given Air Control Area.
     *
     * @param month    the year and month
     * @param areaCode the area code
     * @return a DTO containing the monthly statistics
     */
    MonthlyStatsDTO getMonthlyStatistics(YearMonth month, AreaCode areaCode);
}
