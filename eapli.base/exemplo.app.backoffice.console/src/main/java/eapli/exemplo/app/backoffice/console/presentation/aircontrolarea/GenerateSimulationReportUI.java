package eapli.exemplo.app.backoffice.console.presentation.aircontrolarea;

import eapli.exemplo.flightmanagement.application.GenerateSimulationReportController;
import eapli.framework.io.util.Console;
import eapli.framework.presentation.console.AbstractUI;

import java.io.File;

/**
 * User Interface for US111: Generate a simulation report.
 * 
 * Interacts with the Flight Control Operator (fully in English) to either run
 * a new simulation or load an existing text report, then generates the Markdown report.
 */
public class GenerateSimulationReportUI extends AbstractUI {

    private final GenerateSimulationReportController theController = new GenerateSimulationReportController();

    @Override
    protected boolean doShow() {
        System.out.println("=== Generate Simulation Report (US111) ===\n");

        try {
            loadExistingReportFlow();
        } catch (Exception e) {
            System.out.println("\nERROR GENERATING REPORT:");
            System.out.println(e.getMessage());
        }

        return false;
    }



    private void loadExistingReportFlow() throws Exception {
        System.out.println("\n--- Generate Markdown from Existing Report ---");
        
        String textReportPath = Console.readLine("Path to existing simulation_report.txt: ");
        if (textReportPath == null || textReportPath.trim().isEmpty()) {
            System.out.println("Text report file path cannot be empty.");
            return;
        }

        File textFile = new File(textReportPath);
        if (!textFile.exists()) {
            System.out.println("Error: Specified text report file does not exist.");
            return;
        }

        String defaultMdPath = "scomp/simulation_report.md";
        String mdPath = Console.readLine("Output Markdown path (default: " + defaultMdPath + "): ");
        if (mdPath == null || mdPath.trim().isEmpty()) {
            mdPath = defaultMdPath;
        }

        System.out.println("\nParsing simulation report and generating Markdown...");
        String resultPath = theController.loadReportAndGenerateMarkdown(textReportPath, mdPath);
        
        System.out.println("\nSUCCESS! Markdown report generated successfully from the existing file.");
        System.out.println("Generated Markdown Report: " + new File(resultPath).getAbsolutePath());
    }

    @Override
    public String headline() {
        return "Generate Simulation Report";
    }
}
