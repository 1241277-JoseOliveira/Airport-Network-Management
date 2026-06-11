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

        MonthlyStatsDTO mockedDto = new MonthlyStatsDTO(2026, 6, "EUR01", 100, 2, 150);
        when(reportingRepositoryMock.getMonthlyStatistics(ym, aca)).thenReturn(mockedDto);

        String report = strategy.generateReport(ym, aca);

        assertTrue(report.contains("MONTHLY STATISTICS REPORT"));
        assertTrue(report.contains("Area Code: EUR01"));
        assertTrue(report.contains("Month/Year: 06/2026"));
        assertTrue(report.contains("Controlled Flights: 100"));
        assertTrue(report.contains("Safety Violations:  2"));
        assertTrue(report.contains("Total Flight Plans: 150"));
        
        verify(reportingRepositoryMock, times(1)).getMonthlyStatistics(ym, aca);
    }
}
