package eapli.exemplo.app.backoffice.console.presentation.flightplan;

import eapli.exemplo.flightplanmanagement.application.ImportFlightPlanController;
import eapli.exemplo.flightplanmanagement.domain.FlightPlan;
import eapli.framework.io.util.Console;
import eapli.framework.presentation.console.AbstractUI;

public class ImportFlightPlanUI extends AbstractUI {

    private final ImportFlightPlanController theController = new ImportFlightPlanController();

    @Override
    protected boolean doShow() {
        System.out.println("=== Importar Plano de Voo (DSL) ===\n");
        
        System.out.println("Nota: Podes usar o ficheiro de teste localizado em:");
        System.out.println("eapli.base/exemplo.core/src/test/resources/sample_flight_plan.txt\n");

        final String filePath = Console.readLine("Caminho absoluto para o ficheiro DSL: ");
        final String aircraftRegistrationStr = Console.readLine("Matrícula da Aeronave (ex: CS-TPA) [Opcional]: ");

        try {
            System.out.println("\nA iniciar a análise léxica, sintática e semântica...");
            FlightPlan fp = theController.importFlightPlan(filePath, aircraftRegistrationStr);
            
            System.out.println("\n✅ SUCESSO! Plano de Voo importado e guardado na Base de Dados.");
            System.out.println("ID: " + fp.identity());
            System.out.println("Designador: " + fp.flightDesignator());
            System.out.println("Status: " + fp.status());
            System.out.println("Legs: " + fp.legs().size());
            
        } catch (Exception e) {
            System.out.println("\n❌ ERRO NA IMPORTAÇÃO:");
            System.out.println(e.getMessage());
        }

        return false;
    }

    @Override
    public String headline() {
        return "Importar Plano de Voo";
    }
}
