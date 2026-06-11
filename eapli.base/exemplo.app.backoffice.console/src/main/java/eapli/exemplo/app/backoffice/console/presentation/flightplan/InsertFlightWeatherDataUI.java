package eapli.exemplo.app.backoffice.console.presentation.flightplan;

import eapli.exemplo.flightplanmanagement.application.InsertFlightWeatherDataController;
import eapli.exemplo.flightplanmanagement.domain.FlightPlan;
import eapli.framework.presentation.console.AbstractUI;
import eapli.framework.io.util.Console;

import java.util.List;

/**
 * Console UI for US082 – Insert weather data in a flight plan.
 *
 * <p>Presents the Pilot with a list of eligible (DRAFT or VALIDATED) flight plans,
 * lets them select one, and applies the weather data automatically from the
 * wind record repository. If a previous test result is voided by the new weather
 * data, the system informs the user explicitly (AC5).
 */
public class InsertFlightWeatherDataUI extends AbstractUI {

    private final InsertFlightWeatherDataController controller = new InsertFlightWeatherDataController();

    @Override
    protected boolean doShow() {
        try {
            final List<FlightPlan> plans = controller.listFlightPlans();

            if (plans.isEmpty()) {
                System.out.println("There are no available Flight Plans (DRAFT or VALIDATED).");
                return false;
            }

            System.out.println("\n=== Available Flight Plans ===");
            for (int i = 0; i < plans.size(); i++) {
                System.out.println((i + 1) + ". " + plans.get(i).toString());
            }

            int choice;
            do {
                choice = Console.readInteger("\nSelect the Flight Plan number (1-" + plans.size() + "): ");
                if (choice < 1 || choice > plans.size()) {
                    System.out.println("Invalid selection. Please enter a number between 1 and " + plans.size() + ".");
                }
            } while (choice < 1 || choice > plans.size());

            final FlightPlan selectedPlan = plans.get(choice - 1);
            System.out.println("\nApplying weather data to: " + selectedPlan);

            final String result = controller.applyWeatherToFlightPlan(selectedPlan);
            System.out.println("\n" + result);

        } catch (final IllegalArgumentException e) {
            System.out.println("\nERROR: " + e.getMessage());
        }

        return false;
    }

    @Override
    public String headline() {
        return "Insert Weather Data into Flight Plan (US082)";
    }
}
