package eapli.exemplo.app.backoffice.console.presentation.aircraft;

import eapli.exemplo.aircraftmanagement.application.AddAircraftController;
import eapli.framework.io.util.Console;
import eapli.framework.presentation.console.AbstractUI;
import java.util.Set;

public class AddAircraftUI extends AbstractUI {

    private final AddAircraftController controller = new AddAircraftController();

    @Override
    protected boolean doShow() {
        System.out.println("=== Register New Aircraft in Fleet ===\n");

        try {
            Long modelId = Console.readLong("Aircraft Model Database ID: ");

            // Helpful: List engines for the user
            Set<String> engines = controller.getCertifiedEnginesForModel(modelId);
            System.out.println("Certified Engines for this model: " + engines);

            String registration = Console.readLine("\nAircraft Registration (e.g., CS-TQM): ");
            String companyIata = Console.readLine("Company IATA Code: ");

            String engine = Console.readLine("Select one engine from the list above: ");

            System.out.println("\n--- Seats Configuration ---");
            int firstClass = Console.readInteger("First Class Seats: ");
            int businessClass = Console.readInteger("Business Class Seats: ");
            int economyClass = Console.readInteger("Economy Class Seats: ");
            String country = Console.readLine("\nRegistration Country Code (e.g., PT): ");

            controller.addAircraft(registration, modelId, companyIata, engine,
                    firstClass, businessClass, economyClass, country);

            System.out.println("\n>>> Aircraft registered successfully! <<<");

        } catch (Exception e) {
            System.out.println("\n[ERROR] " + e.getMessage());
        }

        return false;
    }

    @Override
    public String headline() {
        return "Add Aircraft";
    }
}