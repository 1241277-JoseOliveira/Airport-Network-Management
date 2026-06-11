package eapli.exemplo.app.backoffice.console.presentation.report;

import eapli.exemplo.reporting.application.GenerateMonthlyReportController;
import eapli.framework.io.util.Console;
import eapli.framework.presentation.console.AbstractUI;
import java.io.FileWriter;
import java.io.IOException;
import java.time.YearMonth;

public class GenerateMonthlyReportUI extends AbstractUI {

    private final GenerateMonthlyReportController controller = new GenerateMonthlyReportController();

    @Override
    protected boolean doShow() {
        try {
            int year = Console.readInteger("Enter the year (e.g. 2026): ");
            int month = Console.readInteger("Enter the month (1-12): ");
            
            String areaCode = null;
            if (controller.isCurrentUserAdmin()) {
                areaCode = Console.readLine("Enter the Air Control Area Code (e.g. EUR01): ");
            } else {
                System.out.println("Using your assigned Air Control Area.");
            }

            YearMonth ym = YearMonth.of(year, month);

            String reportText = controller.generateReport(ym, areaCode);

            System.out.println("\n--- Preview of the Generated Report ---");
            System.out.println(reportText);

            String filename = "Report_" + areaCode + "_" + year + "_" + month + ".txt";
            try (FileWriter writer = new FileWriter(filename)) {
                writer.write(reportText);
                System.out.println("Report successfully saved to file: " + filename);
            } catch (IOException e) {
                System.out.println("Failed to write report to file: " + e.getMessage());
            }
        } catch (IllegalArgumentException e) {
            System.out.println("\n[ERROR] " + e.getMessage());
        } catch (Exception e) {
            System.out.println("\n[ERROR] An unexpected error occurred: " + e.getMessage());
        }

        return true;
    }

    @Override
    public String headline() {
        return "Generate Monthly Statistics Report";
    }
}
