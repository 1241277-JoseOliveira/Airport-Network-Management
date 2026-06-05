package eapli.exemplo.app.backoffice.console.presentation.aircraft;

import eapli.exemplo.aircraftmanagement.application.CreateAircraftModelController;
import eapli.exemplo.aircraftmanagement.domain.AircraftEngineModel;
import eapli.exemplo.aircraftmanagement.domain.AircraftType;
import eapli.exemplo.aircraftmanagement.domain.EngineType;
import eapli.framework.io.util.Console;
import eapli.framework.presentation.console.AbstractUI;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class CreateAircraftModelUI extends AbstractUI {

    private final CreateAircraftModelController controller = new CreateAircraftModelController();

    @Override
    protected boolean doShow() {
        System.out.println("+= Register New Aircraft Model ================================================+");
        
        String modelName = "";
        while (modelName.trim().isEmpty() || modelName.trim().length() > 8) {
            modelName = Console.readLine("Model Name (e.g., 737 MAX 8): ").trim();
            if (modelName.isEmpty()) {
                System.out.println("The model name cannot be empty.");
            } else if (modelName.length() > 8) {
                System.out.println("The model name cannot exceed 8 characters.");
            }
        }

        System.out.println("\nAvailable/Known Manufacturers in the system:");
        List<String> manufacturersList = new ArrayList<>(controller.getAvailableManufacturers());
        if (manufacturersList.isEmpty()) {
            System.out.println("(No manufacturers registered yet)");
        } else {
            for (int i = 0; i < manufacturersList.size(); i++) {
                System.out.println((i + 1) + ". " + manufacturersList.get(i));
            }
        }
        System.out.println("0. Register New Manufacturer");
        
        int manufOption = -1;
        while (manufOption < 0 || manufOption > manufacturersList.size()) {
            manufOption = Console.readInteger("Select the manufacturer by number: ");
            if (manufOption < 0 || manufOption > manufacturersList.size()) {
                System.out.println("Invalid option.");
            }
        }
        
        String manufacturer;
        if (manufOption == 0) {
            do {
                manufacturer = Console.readLine("Enter the name of the new Manufacturer: ").trim();
                if (manufacturer.isEmpty()) {
                    System.out.println("The manufacturer cannot be empty.");
                }
            } while (manufacturer.isEmpty());
        } else {
            manufacturer = manufacturersList.get(manufOption - 1);
        }

        System.out.println("\nAircraft Type:");
        System.out.println("1 - Passenger");
        System.out.println("2 - Cargo");
        System.out.println("3 - Mixed");
        int typeOption = -1;
        while (typeOption < 1 || typeOption > 3) {
            typeOption = Console.readInteger("Choose the type by number: ");
            if (typeOption < 1 || typeOption > 3) {
                System.out.println("Invalid option.");
            }
        }
        AircraftType type = (typeOption == 2) ? AircraftType.CARGO : (typeOption == 3) ? AircraftType.MIXED : AircraftType.PASSENGER;

        System.out.println("\nAvailable Engine Types (Motorization):");
        EngineType[] engineTypes = EngineType.values();
        for (int i = 0; i < engineTypes.length; i++) {
            System.out.println((i + 1) + ". " + engineTypes[i].name());
        }
        int motorizationOption = -1;
        while (motorizationOption < 1 || motorizationOption > engineTypes.length) {
            motorizationOption = Console.readInteger("Select the motorization by number: ");
            if (motorizationOption < 1 || motorizationOption > engineTypes.length) {
                System.out.println("Invalid option.");
            }
        }
        String motorization = engineTypes[motorizationOption - 1].name();

        double emptyWeight = -1;
        while (emptyWeight <= 0) {
            emptyWeight = Console.readDouble("Empty Weight (kg, > 0): ");
        }
        
        double mtow = -1;
        while (mtow <= emptyWeight) {
            mtow = Console.readDouble("Maximum Take-Off Weight - MTOW (kg, > Empty Weight): ");
            if (mtow <= emptyWeight) {
                System.out.println("The MTOW must be greater than the empty weight.");
            }
        }

        double maxFuel = -1;
        while (maxFuel <= 0) {
            maxFuel = Console.readDouble("Maximum Fuel Capacity (Liters, > 0): ");
        }

        double ceiling = -1;
        while (ceiling <= 0) {
            ceiling = Console.readDouble("Service Ceiling (meters, > 0): ");
        }

        double speed = -1;
        while (speed <= 0) {
            speed = Console.readDouble("Cruise Speed (km/h, > 0): ");
        }

        double wingArea = -1;
        while (wingArea <= 0) {
            wingArea = Console.readDouble("Wing Area (m2, > 0): ");
        }

        double cd = -1;
        while (cd <= 0) {
            cd = Console.readDouble("Drag Coefficient (Cd, > 0): ");
        }

        double cl = -1;
        while (cl <= 0) {
            cl = Console.readDouble("Lift Coefficient (Cl, > 0): ");
        }

        System.out.println("\nAvailable Certified Engine Models:");
        final List<AircraftEngineModel> engineModelsList = new ArrayList<>();
        int engineIndex = 1;
        for (AircraftEngineModel em : controller.getAvailableEngineModels()) {
            engineModelsList.add(em);
            System.out.println(engineIndex + ". " + em.modelName() + " (" + em.manufacturer() + ") - " + em.type());
            engineIndex++;
        }

        if (engineModelsList.isEmpty()) {
            System.out.println("No engine models registered in the system. Please register an engine first.");
            return false;
        }

        final Set<String> selectedEngines = new HashSet<>();
        boolean finishedEngines = false;
        while (!finishedEngines) {
            int selectedIdx = Console.readInteger("Select a certified engine model by number (or 0 to finish): ");
            if (selectedIdx == 0) {
                if (selectedEngines.isEmpty()) {
                    System.out.println("Warning: The aircraft model must have at least one certified engine associated.");
                } else {
                    finishedEngines = true;
                }
            } else if (selectedIdx > 0 && selectedIdx <= engineModelsList.size()) {
                String engineModelName = engineModelsList.get(selectedIdx - 1).modelName().toString();
                if (selectedEngines.add(engineModelName)) {
                    System.out.println("Engine '" + engineModelName + "' successfully added.");
                } else {
                    System.out.println("This engine has already been added.");
                }
            } else {
                System.out.println("Invalid option.");
            }
        }

        int maxCapacity;
        if (type == AircraftType.CARGO) {
            maxCapacity = Console.readInteger("\nMaximum passenger capacity (0 for cargo-only model): ");
        } else {
            do {
                maxCapacity = Console.readInteger("\nMaximum passenger capacity (mandatory, > 0): ");
                if (maxCapacity <= 0) {
                    System.out.println("Passenger or mixed models must have a maximum capacity greater than zero (US070 AC2).");
                }
            } while (maxCapacity <= 0);
        }

        try {
            controller.createAircraftModel(modelName, manufacturer, type, motorization, emptyWeight, mtow, maxFuel, ceiling, speed, wingArea, cd, cl, selectedEngines, maxCapacity);
            System.out.println("\n>>> Aircraft Model successfully registered! <<<");
        } catch (Exception e) {
            System.out.println("\nERROR: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public String headline() {
        return "Register New Aircraft Model";
    }
}