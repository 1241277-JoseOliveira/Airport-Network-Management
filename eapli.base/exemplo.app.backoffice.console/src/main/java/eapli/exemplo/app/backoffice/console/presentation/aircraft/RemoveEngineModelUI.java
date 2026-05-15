package eapli.exemplo.app.backoffice.console.presentation.aircraft;

import eapli.exemplo.aircraftmanagement.application.AddAircraftController;
import eapli.exemplo.aircraftmanagement.application.RemoveEngineModelController;
import eapli.exemplo.aircraftmanagement.domain.EngineFuelType;
import eapli.exemplo.aircraftmanagement.domain.EngineType;
import eapli.framework.io.util.Console;
import eapli.framework.presentation.console.AbstractUI;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class RemoveEngineModelUI extends AbstractUI {
    private final RemoveEngineModelController removeController = new RemoveEngineModelController();
    private final AddAircraftController addController = new AddAircraftController();

    @Override
    protected boolean doShow() {
        System.out.println("=== Remove Engine Model from Aircraft Model ===\n");

        try {
            Long modelId = Console.readLong("Aircraft Model Database ID: ");

            // Helpful: List engines for the user
            Set<String> engines = addController.getCertifiedEnginesForModel(modelId);
            System.out.println("Certified Engines for this model: " + engines);

            String engine = Console.readLine("Select one engine from the list above: ");

            Map.Entry<String, Boolean> result = removeController.RemoveEngineModel(engine, modelId);

            System.out.println("\n" + result.getKey());

        } catch (Exception e) {
            System.out.println("\n[ERROR] " + e.getMessage());
        }

        return false;
    }

    @Override
    public String headline() {
        return "Remove Engine Model from Aircraft Model";
    }
}
