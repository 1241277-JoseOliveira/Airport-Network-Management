package eapli.exemplo.app.backoffice.console.presentation.flightplan;

import eapli.exemplo.flightplanmanagement.application.InsertFlightWeatherDataController;
import eapli.exemplo.flightplanmanagement.domain.FlightPlan;
import eapli.framework.presentation.console.AbstractUI;
import eapli.framework.io.util.Console;

import java.util.List;

public class InsertFlightWeatherDataUI extends AbstractUI {

    InsertFlightWeatherDataController controller = new InsertFlightWeatherDataController();

    @Override
    protected boolean doShow() {

        try {
            List<FlightPlan> plans = controller.ListFlightPlans();

            if(plans.isEmpty())
            {
                System.out.println("There are no available Flight Plans");
                return false;
            }

            System.out.println("=== Available Flight Plans ===");
            for(int i = 0; i < plans.size(); i++)
                System.out.println((i+1) + ". " + plans.get(i).toString());

            int id;

            do {
                id = Console.readInteger("\nInsert the number of the Flight you wish to select: ");
                if(id < 1 || id >= plans.size())
                    System.out.println("Invalid number!");
            }while (id < 1 || id >= plans.size());

            FlightPlan plan = plans.get(id-1);
            System.out.println(controller.ApplyWeatherToFlightPlan(plan));

        } catch (final IllegalArgumentException e) {
            System.out.println("\n ERRO: " + e.getMessage());
        }

        return false;
    }

    @Override
    public String headline() {
        return "Insert Flight Weather Data";
    }
}
