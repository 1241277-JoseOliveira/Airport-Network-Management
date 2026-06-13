package eapli.exemplo.reporting.application;

import eapli.exemplo.reporting.application.template.MonthlyStatisticsReportTemplate;
import eapli.exemplo.reporting.dto.MonthlyStatsDTO;
import eapli.exemplo.reporting.repositories.ReportDataStrategy;

public class ReportingService {

    private final ReportDataStrategy<MonthlyStatsDTO> dataStrategy;

    public ReportingService(ReportDataStrategy<MonthlyStatsDTO> dataStrategy) {
        this.dataStrategy = dataStrategy;
    }

    public String generateMonthlyReport(int year, int month, String areaCode) {
        MonthlyStatsDTO data = dataStrategy.collectData(year, month, areaCode);
        MonthlyStatisticsReportTemplate template = new MonthlyStatisticsReportTemplate();
        return template.generate(data);
    }
}
