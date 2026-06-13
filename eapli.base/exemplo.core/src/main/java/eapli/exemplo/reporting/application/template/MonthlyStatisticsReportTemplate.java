package eapli.exemplo.reporting.application.template;

import eapli.exemplo.reporting.dto.MonthlyStatsDTO;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class MonthlyStatisticsReportTemplate extends ReportTemplate<MonthlyStatsDTO> {

    private String areaCode;
    private int year;
    private int month;

    @Override
    protected String buildHeader() {
        return "====================================================\n\n" +
               "MONTHLY STATISTICS REPORT\n";
    }

    @Override
    protected String buildBody(MonthlyStatsDTO data) {
        this.areaCode = data.getAreaCode();
        this.year = data.getYear();
        this.month = data.getMonth();

        StringBuilder sb = new StringBuilder();
        
        sb.append(String.format("Area Code   : %s\n\n", data.getAreaCode()));
        // Note: Java's Month class can format the name, or we can just use the number if we want to keep it simple. Let's assume May 2026 for output format string.
        sb.append(String.format("Period      : %02d/%d\n\n", data.getMonth(), data.getYear()));
        sb.append(String.format("Generated   : %s\n", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))));
        
        sb.append("SECTION 1 — FLIGHT ACTIVITY\n");
        sb.append(String.format("Total Controlled Flights : %d\n\n", data.getTotalFlights()));
        sb.append(String.format("Scheduled              : %d\n", data.getScheduledFlights()));
        sb.append(String.format("Completed              : %d\n", data.getCompletedFlights()));
        sb.append(String.format("Cancelled              : %d\n", data.getCancelledFlights()));
        sb.append(String.format("Pending                : %d\n\n", data.getPendingFlights()));
        
        sb.append("Flight Status Distribution:\n\n");
        sb.append(buildAsciiBar("SCHEDULED", data.getScheduledFlights(), data.getTotalFlights(), 10));
        sb.append("\n");
        sb.append(buildAsciiBar("COMPLETED", data.getCompletedFlights(), data.getTotalFlights(), 10));
        sb.append("\n");
        sb.append(buildAsciiBar("CANCELLED", data.getCancelledFlights(), data.getTotalFlights(), 10));
        sb.append("\n");
        sb.append(buildAsciiBar("PENDING", data.getPendingFlights(), data.getTotalFlights(), 10));
        sb.append("====================================================\n");
        
        sb.append("SECTION 2 — FLIGHT PLAN ACTIVITY\n");
        sb.append(String.format("Total Flight Plans       : %d\n\n", data.getTotalFlightPlans()));
        sb.append(String.format("Draft                  : %d\n", data.getDraftFlightPlans()));
        sb.append(String.format("Approved/Other         : %d\n\n", data.getApprovedFlightPlans()));
        
        sb.append("Flight Plan Status:\n\n");
        sb.append(buildAsciiBar("DRAFT", data.getDraftFlightPlans(), data.getTotalFlightPlans(), 10));
        sb.append("\n");
        sb.append(buildAsciiBar("APPROVED", data.getApprovedFlightPlans(), data.getTotalFlightPlans(), 10));
        sb.append("====================================================\n");

        sb.append("SECTION 3 — OPERATIONAL SUMMARY\n");
        sb.append(String.format("Distinct Aircraft Operated : %d\n\n", data.getDistinctAircraftOperated()));
        sb.append("Data Source                : Database (JPA)\n\n");
        sb.append(String.format("Reporting Area             : %s", data.getAreaCode()));

        return sb.toString();
    }

    private String buildAsciiBar(String label, long value, long total, int barWidth) {
        if (total == 0) return String.format("%-10s [%-" + barWidth + "s] %3d%%\n", label, "", 0);
        int filled = (int) Math.round((double) value / total * barWidth);
        String bar = "#".repeat(filled) + " ".repeat(barWidth - filled);
        int pct = (int) Math.round((double) value / total * 100);
        return String.format("%-10s [%s] %3d%%\n", label, bar, pct);
    }

    @Override
    protected void export(String content) {
        String filename = "Report_" + areaCode + "_" + year + "_" + month + ".txt";
        try (FileWriter writer = new FileWriter(filename)) {
            writer.write(content);
            System.out.println("Report successfully saved to file: " + filename);
        } catch (IOException e) {
            System.out.println("Failed to write report to file: " + e.getMessage());
        }
    }
}
