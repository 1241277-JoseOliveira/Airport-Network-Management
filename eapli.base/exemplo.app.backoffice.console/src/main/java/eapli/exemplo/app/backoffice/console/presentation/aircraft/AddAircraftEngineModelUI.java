package eapli.exemplo.app.backoffice.console.presentation.aircraft;

import eapli.exemplo.aircraftmanagement.application.AddAircraftEngineModelController;
import eapli.exemplo.aircraftmanagement.domain.EngineFuelType;
import eapli.exemplo.aircraftmanagement.domain.EngineType;
import eapli.framework.io.util.Console;
import eapli.framework.presentation.console.AbstractUI;

import java.util.Arrays;
import java.util.List;

public class AddAircraftEngineModelUI extends AbstractUI {

    private final AddAircraftEngineModelController controller = new AddAircraftEngineModelController();

    @Override
    protected boolean doShow() {
        System.out.println("=== Register New Aircraft Engine Model ===\n");

        try {
            String modelName = Console.readLine("Engine Model Name (e.g., CFM LEAP-1B): ");
            String manufacturer = Console.readLine("Manufacturer (e.g., CFM International): ");

            System.out.println("\nSelect Engine Type:");
            List<EngineType> types = Arrays.asList(EngineType.values());
            for (int i = 0; i < types.size(); i++) {
                System.out.println((i + 1) + ". " + types.get(i));
            }
            int typeIdx = Console.readInteger("Option: ") - 1;
            if (typeIdx < 0 || typeIdx >= types.size()) {
                System.out.println("Invalid Engine Type selected.");
                return false;
            }
            EngineType selectedType = types.get(typeIdx);

            double power = Console.readDouble("Power (numeric value in kN or HP, e.g., 150.5): ");

            System.out.println("\nSelect Fuel Type:");
            List<EngineFuelType> fuelTypes = Arrays.asList(EngineFuelType.values());
            for (int i = 0; i < fuelTypes.size(); i++) {
                System.out.println((i + 1) + ". " + fuelTypes.get(i));
            }
            int fuelIdx = Console.readInteger("Option: ") - 1;
            if (fuelIdx < 0 || fuelIdx >= fuelTypes.size()) {
                System.out.println("Invalid Fuel Type selected.");
                return false;
            }
            EngineFuelType selectedFuel = fuelTypes.get(fuelIdx);

            double efficiency = Console.readDouble("Efficiency (Specific Fuel Consumption - numeric value): ");

            controller.addAircraftEngineModel(modelName, manufacturer, selectedType, power, selectedFuel, efficiency);

            System.out.println("\n>>> Aircraft Engine Model registered successfully! <<<");

        } catch (Exception e) {
            System.out.println("\n[ERROR] " + e.getMessage());
        }

        return false;
    }

    @Override
    public String headline() {
        return "Add Aircraft Engine Model";
    }
}
