package eapli.exemplo.reporting.application;

import eapli.exemplo.aircontrolarea.domain.AreaCode;
import eapli.exemplo.infrastructure.persistence.PersistenceContext;
import java.time.YearMonth;

/**
 * Adapter strategy to generate the Monthly Statistics Report.
 * Orchestrates the ReportingService and injects the JpaMonthlyDataStrategy.
 */
public class MonthlyStatisticsReportStrategy implements ReportStrategy {

    private final ReportingService reportingService;

    public MonthlyStatisticsReportStrategy() {
        // Inject dependencies via constructor as required
        this.reportingService = new ReportingService(PersistenceContext.repositories().reportDataStrategy());
    }

    public MonthlyStatisticsReportStrategy(eapli.exemplo.reporting.repositories.ReportDataStrategy<eapli.exemplo.reporting.dto.MonthlyStatsDTO> strategy) {
        this.reportingService = new ReportingService(strategy);
    }

    @Override
    public String generateReport(YearMonth month, AreaCode operatorArea, String operatorUsername) {
        return reportingService.generateMonthlyReport(month.getYear(), month.getMonthValue(), operatorArea.toString());
    }
}
