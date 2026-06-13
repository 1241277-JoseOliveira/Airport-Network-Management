package eapli.exemplo.app.backoffice.console.presentation.flightplan;

import eapli.exemplo.flightplanmanagement.application.ValidateFlightPlanController;
import eapli.exemplo.flightplanmanagement.domain.FlightPlan;
import eapli.exemplo.flightplanmanagement.domain.SimulationResult;
import eapli.framework.io.util.Console;
import eapli.framework.presentation.console.AbstractUI;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ValidateFlightPlanUI extends AbstractUI {

    private final ValidateFlightPlanController controller = new ValidateFlightPlanController();

    @Override
    protected boolean doShow() {
        System.out.println("== Validate Flight Plan (Batch) ==\n");

        try {
            Map<String, List<FlightPlan>> blocks = controller.groupDraftFlightPlansByConcurrency();

            if (blocks.isEmpty()) {
                System.out.println("No DRAFT flight plans found.");
                return false;
            }

            System.out.println("=== SELECIONAR BLOCO DE TRÁFEGO (VOOS CONCORRENTES) ===");
            List<String> blockNames = new ArrayList<>(blocks.keySet());
            for (int i = 0; i < blockNames.size(); i++) {
                String name = blockNames.get(i);
                int count = blocks.get(name).size();
                System.out.printf("%d. Bloco: %s (Contém %d voos sobrepostos)\n", (i + 1), name, count);
            }
            
            int blockChoice = Console.readInteger("\nSelecione um bloco (0 para cancelar): ");
            if (blockChoice == 0) return false;
            if (blockChoice < 1 || blockChoice > blockNames.size()) {
                System.out.println("Invalid selection.");
                return false;
            }

            String selectedBlockName = blockNames.get(blockChoice - 1);
            List<FlightPlan> blockFlights = blocks.get(selectedBlockName);
            
            // Loop for multiple selection
            List<FlightPlan> selectedForSimulation = new ArrayList<>();
            while (true) {
                System.out.println("\n=== VOOS CONCORRENTES NO BLOCO SELECIONADO ===");
                System.out.println("Estado da sua seleção para simulação:");
                for (int i = 0; i < blockFlights.size(); i++) {
                    FlightPlan fp = blockFlights.get(i);
                    String from = fp.legs().isEmpty() ? "?" : fp.legs().get(0).departure().airport().toString();
                    String to = fp.legs().isEmpty() ? "?" : fp.legs().get(fp.legs().size() - 1).arrival().airport().toString();
                    String time = fp.legs().isEmpty() ? "?" : fp.legs().get(0).departure().dateTime().toLocalTime().toString();
                    boolean isSelected = selectedForSimulation.contains(fp);
                    System.out.printf("[%s] %d. %s — %s → %s — Partida: %s\n", isSelected ? "X" : " ", (i + 1), fp.flightDesignator().value(), from, to, time);
                }
                
                String input = Console.readLine("\nIntroduza o número do voo para o selecionar/deselecionar.\n(Introduza 'C' para Confirmar Simulação ou '0' para Cancelar): ");
                if (input.equalsIgnoreCase("C")) {
                    break;
                } else if (input.equals("0")) {
                    return false;
                } else {
                    try {
                        int num = Integer.parseInt(input);
                        if (num >= 1 && num <= blockFlights.size()) {
                            FlightPlan chosen = blockFlights.get(num - 1);
                            if (selectedForSimulation.contains(chosen)) {
                                selectedForSimulation.remove(chosen);
                            } else {
                                selectedForSimulation.add(chosen);
                            }
                        } else {
                            System.out.println("Invalid selection.");
                        }
                    } catch (NumberFormatException e) {
                        System.out.println("Invalid input.");
                    }
                }
            }
            
            if (selectedForSimulation.isEmpty()) {
                System.out.println("Nenhum voo selecionado para simulação. Cancelando...");
                return false;
            }

            System.out.println("\nRunning batch simulation for " + selectedForSimulation.size() + " flights... please wait.\n");

            SimulationResult result = controller.validateFlightPlansBatch(selectedForSimulation);

            System.out.println(result.toString());
            
            if (result.passed()) {
                System.out.println("All selected flight plans in this batch are now VALIDATED.");
            } else {
                System.out.println("CRITICAL FAILURE: Batch simulation failed. All flights remain in DRAFT status.");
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
        return "Validate Flight Plans (Batch / Concurrency)";
    }
}
