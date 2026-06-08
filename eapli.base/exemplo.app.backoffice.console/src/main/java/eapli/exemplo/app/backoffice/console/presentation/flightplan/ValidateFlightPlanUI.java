package eapli.exemplo.app.backoffice.console.presentation.flightplan;

import eapli.exemplo.flightplanmanagement.application.ValidateFlightPlanController;
import eapli.exemplo.flightplanmanagement.domain.FlightPlan;
import eapli.exemplo.flightplanmanagement.domain.SimulationResult;
import eapli.framework.io.util.Console;
import eapli.framework.presentation.console.AbstractUI;

import java.util.ArrayList;
import java.util.List;

public class ValidateFlightPlanUI extends AbstractUI {

    private final ValidateFlightPlanController controller = new ValidateFlightPlanController();

    @Override
    protected boolean doShow() {
        System.out.println("== Validate Flight Plan ==\n");

        try {
            Iterable<FlightPlan> iterable = controller.listDraftFlightPlans();
            List<FlightPlan> draftPlans = new ArrayList<>();
            iterable.forEach(draftPlans::add);

            if (draftPlans.isEmpty()) {
                System.out.println("No DRAFT flight plans found.");
                return false;
            }

            System.out.println("Your DRAFT flight plans:");
            for (int i = 0; i < draftPlans.size(); i++) {
                FlightPlan fp = draftPlans.get(i);
                String from = fp.legs().isEmpty() ? "?" : fp.legs().get(0).departure().airport().toString();
                String to = fp.legs().isEmpty() ? "?" : fp.legs().get(fp.legs().size() - 1).arrival().airport().toString();
                String date = fp.legs().isEmpty() ? "?" : fp.legs().get(0).departure().dateTime().toLocalDate().toString();
                System.out.printf("%d. %s — %s → %s — %s\n", (i + 1), fp.flightDesignator().value(), from, to, date);
            }

            int choice = Console.readInteger("\nSelect flight plan (0 to cancel): ");
            if (choice == 0) {
                return false;
            }

            if (choice < 1 || choice > draftPlans.size()) {
                System.out.println("Invalid selection.");
                return false;
            }

            FlightPlan selectedPlan = draftPlans.get(choice - 1);

            System.out.println("\nRunning simulation... please wait.\n");

            SimulationResult result = controller.validateFlightPlan(selectedPlan);

            System.out.println(result.toString());
            
            if (result.passed()) {
                System.out.println("Flight plan " + selectedPlan.flightDesignator().value() + " is now VALIDATED.");
            } else {
                System.out.println("Flight plan remains in DRAFT status.");
                System.out.println("Review the simulation report for details.");
            }

        } catch (Exception e) {
            System.out.println("\n⚠️ Could not run simulation: " + e.getMessage());
            System.out.println("Please ensure the simulator is compiled and available.");
        }

        return false;
    }

    @Override
    public String headline() {
        return "Validate Flight Plan";
    }
}
