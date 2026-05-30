package eapli.exemplo.app.backoffice.console.presentation.weather;

import eapli.exemplo.weathermanagement.application.BulkImportResult;
import eapli.exemplo.weathermanagement.application.ImportBulkWeatherDataController;
import eapli.framework.io.util.Console;
import eapli.framework.presentation.console.AbstractUI;

/**
 * Console UI for US042 — Import Bulk Wind Weather Data.
 *
 * <p>Asks the user for the full path to a CSV file, delegates to
 * {@link ImportBulkWeatherDataController}, and prints the
 * {@link BulkImportResult} summary. Invalid argument or I/O errors are
 * reported clearly, without printing a stack trace.
 */
@SuppressWarnings("squid:S106")
public class ImportBulkWeatherDataUI extends AbstractUI {

    private final ImportBulkWeatherDataController controller =
            new ImportBulkWeatherDataController();

    @Override
    protected boolean doShow() {
        System.out.println("\n--- Import Bulk Wind Weather Data ---");

        final String filePath = Console.readLine("Full path to the CSV file: ").trim();
        if (filePath.isEmpty()) {
            System.out.println("[CANCELLED] No file path provided.");
            return false;
        }

        try {
            final BulkImportResult result = controller.importFromFile(filePath);

            System.out.println("\n>>> Import completed <<<");
            System.out.println(result.toString());
            if (!result.errorMessages().isEmpty()) {
                System.out.println("\nError details:");
                result.errorMessages().forEach(msg -> System.out.println("  [!] " + msg));
            }

        } catch (final IllegalArgumentException e) {
            System.out.println("\n[ERROR] " + e.getMessage());
        }

        return true;
    }

    @Override
    public String headline() {
        return "Import Bulk Wind Weather Data (US042)";
    }
}
