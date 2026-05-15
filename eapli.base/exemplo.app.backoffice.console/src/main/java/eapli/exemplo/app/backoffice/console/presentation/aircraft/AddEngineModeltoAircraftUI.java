package eapli.exemplo.app.backoffice.console.presentation.aircraft;

import eapli.exemplo.aircraftmanagement.application.AddEngineModeltoAircraftController;
import eapli.exemplo.aircraftmanagement.domain.AircraftEngineModel;
import eapli.exemplo.aircraftmanagement.domain.AircraftModel;
import eapli.framework.io.util.Console;
import eapli.framework.presentation.console.AbstractUI;

public class AddEngineModeltoAircraftUI extends AbstractUI {

    private final AddEngineModeltoAircraftController controller = new AddEngineModeltoAircraftController();

    @Override
    protected boolean doShow() {
        System.out.println("=== Add Engine Model to Aircraft Model ===\n");

        try {
            final Iterable<AircraftModel> aircraftModels = controller.aircraftModels();
            if (!aircraftModels.iterator().hasNext()) {
                System.out.println("Não existem modelos de avião registados. Registe um modelo primeiro (opção 1).");
                return false;
            }

            System.out.println("--- Modelos de avião disponíveis ---");
            System.out.printf("%-6s | %-25s | %-20s | %s%n", "ID", "Modelo", "Fabricante", "Motores já certificados");
            System.out.println("------------------------------------------------------------------------------");
            for (final AircraftModel model : aircraftModels) {
                System.out.printf("%-6d | %-25s | %-20s | %s%n",
                        model.identity(),
                        model.modelName(),
                        model.manufacturer(),
                        model.certifiedEngines());
            }
            System.out.println();

            final Iterable<AircraftEngineModel> engineModels = controller.engineModels();
            if (!engineModels.iterator().hasNext()) {
                System.out.println("Não existem modelos de motor registados. Registe um motor primeiro (opção 3).");
                return false;
            }

            System.out.println("--- Modelos de motor disponíveis ---");
            System.out.printf("%-6s | %-25s | %-20s%n", "ID", "Modelo", "Fabricante");
            System.out.println("-------------------------------------------------------------");
            for (final AircraftEngineModel engine : engineModels) {
                System.out.printf("%-6d | %-25s | %-20s%n",
                        engine.identity(),
                        engine.modelName().toString(),
                        engine.manufacturer().toString());
            }
            System.out.println();

            final String aircraftModelId = Console.readLine("ID do modelo de avião: ");
            final String engineModelId = Console.readLine("ID do modelo de motor: ");

            controller.addEngineModelToAircraft(aircraftModelId, engineModelId);

            System.out.println("\n>>> Engine Model added to Aircraft Model successfully! <<<");

        } catch (final Exception e) {
            System.out.println("\n[ERROR] " + e.getMessage());
        }

        return false;
    }

    @Override
    public String headline() {
        return "Add Engine Model to Aircraft Model";
    }
}
