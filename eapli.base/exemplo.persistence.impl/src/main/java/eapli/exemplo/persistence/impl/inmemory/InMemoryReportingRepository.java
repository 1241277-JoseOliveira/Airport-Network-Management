package eapli.exemplo.persistence.impl.inmemory;

import eapli.exemplo.aircontrolarea.domain.AreaCode;
import eapli.exemplo.reporting.dto.MonthlyStatsDTO;
import eapli.exemplo.reporting.repositories.ReportingRepository;
import java.time.YearMonth;

public class InMemoryReportingRepository implements ReportingRepository {

    @Override
    public MonthlyStatsDTO getMonthlyStatistics(YearMonth month, AreaCode areaCode) {
        return new MonthlyStatsDTO(month.getYear(), month.getMonthValue(), areaCode.toString(), 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L);
    }
}
