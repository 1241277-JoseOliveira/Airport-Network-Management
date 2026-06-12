package eapli.exemplo.reporting.application;

import eapli.exemplo.aircontrolarea.domain.AreaCode;
import eapli.exemplo.reporting.dto.MonthlyStatsDTO;
import eapli.exemplo.reporting.repositories.ReportingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.time.YearMonth;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

public class MonthlyStatisticsReportStrategyTest {

    private ReportingRepository reportingRepositoryMock;
    private MonthlyStatisticsReportStrategy strategy;

    @BeforeEach
    public void setUp() {
        reportingRepositoryMock = mock(ReportingRepository.class);
        strategy = new MonthlyStatisticsReportStrategy(reportingRepositoryMock);
    }

    @Test
    public void ensureReportIsGeneratedCorrectly() {
        YearMonth ym = YearMonth.of(2026, 6);
        AreaCode aca = new AreaCode("EUR01");

        MonthlyStatsDTO mockedDto = new MonthlyStatsDTO(2026, 6, "EUR01", 100, 150);
        when(reportingRepositoryMock.getMonthlyStatistics(ym, aca)).thenReturn(mockedDto);

        String report = strategy.generateReport(ym, aca, "test.operator");

        assertTrue(report.contains("ALSAFE - MONTHLY STATISTICS REPORT"));
        assertTrue(report.contains("AIR CONTROL AREA : EUR01"));
        assertTrue(report.contains("OPERATOR         : test.operator"));
        assertTrue(report.contains("REPORTING PERIOD : 06/2026"));
        assertTrue(report.contains("Total Controlled Flights       : 100"));
        assertTrue(report.contains("Total Flight Plans Processed   : 150"));
        assertTrue(report.contains("Flight Execution Ratio         : 66.67 %"));
        assertTrue(report.contains("Average Flights / Day          : 3.33"));
        
        verify(reportingRepositoryMock, times(1)).getMonthlyStatistics(ym, aca);
    }
}
