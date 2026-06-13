package eapli.exemplo.reporting.application;

import eapli.exemplo.aircontrolarea.domain.AreaCode;
import eapli.exemplo.reporting.dto.MonthlyStatsDTO;
import eapli.exemplo.reporting.repositories.ReportDataStrategy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.YearMonth;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

public class MonthlyStatisticsReportStrategyTest {

    private ReportDataStrategy<MonthlyStatsDTO> strategyMock;
    private MonthlyStatisticsReportStrategy strategy;

    @BeforeEach
    public void setUp() {
        strategyMock = mock(ReportDataStrategy.class);
        strategy = new MonthlyStatisticsReportStrategy(strategyMock);
    }

    @Test
    public void ensureReportIsGeneratedCorrectly() {
        YearMonth ym = YearMonth.of(2026, 6);
        AreaCode aca = new AreaCode("EUR01");

        MonthlyStatsDTO mockedDto = new MonthlyStatsDTO(
            2026, 6, "EUR01", 
            10, 3, 4, 1, 2, // flight metrics
            5, 2, 3,       // plan metrics
            3              // distinct aircraft
        );
        
        when(strategyMock.collectData(2026, 6, "EUR01")).thenReturn(mockedDto);

        String report = strategy.generateReport(ym, aca, "test.operator");

        assertTrue(report.contains("MONTHLY STATISTICS REPORT"));
        assertTrue(report.contains("SECTION 1 — FLIGHT ACTIVITY"));
        assertTrue(report.contains("SECTION 2 — FLIGHT PLAN ACTIVITY"));
        assertTrue(report.contains("SECTION 3 — OPERATIONAL SUMMARY"));
        
        assertTrue(report.contains("Total Controlled Flights : 10"));
        assertTrue(report.contains("Scheduled              : 3"));
        assertTrue(report.contains("Total Flight Plans       : 5"));
        assertTrue(report.contains("Draft                  : 2"));
        assertTrue(report.contains("Distinct Aircraft Operated : 3"));
        
        // Check ASCII Bar generation logic (3 out of 10 is 30%)
        assertTrue(report.contains("SCHEDULED  [###       ]  30%"));
        
        verify(strategyMock, times(1)).collectData(2026, 6, "EUR01");
    }
}
