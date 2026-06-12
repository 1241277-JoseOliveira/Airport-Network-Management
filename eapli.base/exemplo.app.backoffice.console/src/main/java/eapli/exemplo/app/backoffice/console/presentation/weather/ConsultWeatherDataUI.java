package eapli.exemplo.app.backoffice.console.presentation.weather;

import eapli.exemplo.aircontrolarea.domain.AirControlArea;
import eapli.exemplo.weathermanagement.application.ConsultWeatherDataController;
import eapli.exemplo.weathermanagement.dto.WeatherDataDTO;
import eapli.framework.io.util.Console;
import eapli.framework.presentation.console.AbstractUI;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/**
 * Console UI for US043 — Consult Weather Data.
 *
 * @author US043
 */
public class ConsultWeatherDataUI extends AbstractUI {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private final ConsultWeatherDataController controller = new ConsultWeatherDataController();

    @Override
    protected boolean doShow() {
        System.out.println("=== Consult Weather Data ===");

        // List available Air Control Areas
        final Iterable<AirControlArea> areas = controller.airControlAreas();
        final List<AirControlArea> areaList = new ArrayList<>();
        for (final AirControlArea area : areas) {
            areaList.add(area);
        }

        if (areaList.isEmpty()) {
            System.out.println("No Air Control Areas registered in the system.");
            return false;
        }

        System.out.println("\nAvailable Air Control Areas:");
        for (int i = 0; i < areaList.size(); i++) {
            System.out.println((i + 1) + ". " + areaList.get(i).areaCode());
        }

        final int selected = Console.readInteger("\nSelect an Air Control Area (or 0 to cancel): ");
        if (selected == 0) {
            System.out.println("Operation cancelled.");
            return false;
        }
        if (selected < 1 || selected > areaList.size()) {
            System.out.println("Invalid option.");
            return false;
        }

        final String areaCode = areaList.get(selected - 1).areaCode().toString();

        // Read reference date
        LocalDate referenceDate = null;
        while (referenceDate == null) {
            final String dateStr = Console.readLine("Reference date (yyyy-MM-dd): ");
            try {
                referenceDate = LocalDate.parse(dateStr.trim(), DATE_FORMATTER);
            } catch (final DateTimeParseException e) {
                System.out.println("Invalid date format. Please use yyyy-MM-dd (e.g. 2026-06-22).");
            }
        }

        try {
            final List<WeatherDataDTO> results = controller.consultWeatherData(areaCode, referenceDate);

            if (results.isEmpty()) {
                System.out.println("\nNo weather data found for area '" + areaCode
                        + "' on " + referenceDate + ".");
            } else {
                System.out.println("\nWeather data for area '" + areaCode + "' on " + referenceDate + ":");
                System.out.println("─".repeat(60));
                for (final WeatherDataDTO dto : results) {
                    System.out.println("Source     : " + dto.source);
                    System.out.println("Date       : " + dto.referenceDate);
                    System.out.println("Conditions : " + dto.conditions.size() + " record(s)");
                    for (final String condition : dto.conditions) {
                        System.out.println("  - " + condition);
                    }
                    System.out.println("─".repeat(60));
                }
            }
        } catch (final IllegalArgumentException e) {
            System.out.println("\nERROR: " + e.getMessage());
        }

        return false;
    }

    @Override
    public String headline() {
        return "Consult Weather Data (US043)";
    }
}
