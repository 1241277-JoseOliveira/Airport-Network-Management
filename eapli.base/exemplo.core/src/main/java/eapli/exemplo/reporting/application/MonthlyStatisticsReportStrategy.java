package eapli.exemplo.reporting.application;

import eapli.exemplo.aircontrolarea.domain.AreaCode;
import eapli.exemplo.infrastructure.persistence.PersistenceContext;
import eapli.exemplo.reporting.dto.MonthlyStatsDTO;
import eapli.exemplo.reporting.repositories.ReportingRepository;
import java.time.YearMonth;

/**
 * Concrete strategy to generate the Monthly Statistics Report.
 * Uses the ReportingRepository to fetch DTOs.
 */
public class MonthlyStatisticsReportStrategy implements ReportStrategy {

    private final ReportingRepository reportingRepository;

    public MonthlyStatisticsReportStrategy() {
        this.reportingRepository = PersistenceContext.repositories().reporting();
    }

    public MonthlyStatisticsReportStrategy(ReportingRepository reportingRepository) {
        this.reportingRepository = reportingRepository;
    }

    @Override
    public String generateReport(YearMonth month, AreaCode operatorArea) {
        // Here we could add business logic to verify if operatorArea matches the user's actual area
        // if that was not already verified by the controller.
        
        MonthlyStatsDTO stats = reportingRepository.getMonthlyStatistics(month, operatorArea);

        return buildPlainTextReport(stats);
    }

    private String buildPlainTextReport(MonthlyStatsDTO stats) {
        StringBuilder sb = new StringBuilder();
        sb.append("====================================================\n");
        sb.append(" MONTHLY STATISTICS REPORT\n");
        sb.append("====================================================\n");
        sb.append(" Area Code: ").append(stats.areaCode).append("\n");
        sb.append(" Month/Year: ").append(String.format("%02d", stats.month)).append("/").append(stats.year).append("\n");
        sb.append("----------------------------------------------------\n");
        sb.append(" Controlled Flights: ").append(stats.totalControlledFlights).append("\n");
        sb.append(" Safety Violations:  ").append(stats.safetyViolations).append("\n");
        sb.append(" Total Flight Plans: ").append(stats.totalFlightPlans).append("\n");
        sb.append("====================================================\n");

        return sb.toString();
    }
}
