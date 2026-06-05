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
        System.out.println("Please select an option:");
        System.out.println("1. Run a new simulation and generate Markdown report");
        System.out.println("2. Generate Markdown report from an existing simulation text report");
        System.out.println("0. Back");

        int option = Console.readInteger("\nSelect option: ");

        if (option == 0) {
            return false;
        }

        try {
            if (option == 1) {
                runNewSimulationFlow();
            } else if (option == 2) {
                loadExistingReportFlow();
            } else {
                System.out.println("Invalid option selected.");
            }
        } catch (Exception e) {
            System.out.println("\nERROR GENERATING REPORT:");
            System.out.println(e.getMessage());
        }

        return false;
    }

    private void runNewSimulationFlow() throws Exception {
        System.out.println("\n--- Run New Simulation ---");
        
        String csvPath = Console.readLine("Path to flights CSV file (e.g. scomp/test_extended.csv): ");
        if (csvPath == null || csvPath.trim().isEmpty()) {
            System.out.println("CSV file path cannot be empty.");
            return;
        }

        // Validate CSV file exists
        File csvFile = new File(csvPath);
        if (!csvFile.exists()) {
            System.out.println("Warning: Specified CSV file path was not found directly. Attempting relative path check...");
        }

        double safetyDist = 500.0;
        String safetyDistStr = Console.readLine("Safety distance in meters (default 500.0): ");
        if (safetyDistStr != null && !safetyDistStr.trim().isEmpty()) {
            safetyDist = Double.parseDouble(safetyDistStr.trim());
        }

        int maxViolations = 3;
        String maxViolationsStr = Console.readLine("Max violations before aborting (default 3): ");
        if (maxViolationsStr != null && !maxViolationsStr.trim().isEmpty()) {
            maxViolations = Integer.parseInt(maxViolationsStr.trim());
        }

        double timestep = 60.0;
        String timestepStr = Console.readLine("Timestep size in seconds (default 60.0): ");
        if (timestepStr != null && !timestepStr.trim().isEmpty()) {
            timestep = Double.parseDouble(timestepStr.trim());
        }

        String defaultMdPath = "scomp/simulation_report.md";
        String mdPath = Console.readLine("Output Markdown path (default: " + defaultMdPath + "): ");
        if (mdPath == null || mdPath.trim().isEmpty()) {
            mdPath = defaultMdPath;
        }

        System.out.println("\nInitializing SCOMP C simulator...");
        System.out.println("Compiling and executing simulator... Please wait.");
        
        String resultPath = theController.runSimulationAndGenerateMarkdown(csvPath, safetyDist, maxViolations, timestep, mdPath);
        
        System.out.println("\nSUCCESS! Simulation completed and report generated successfully.");
        System.out.println("Generated Markdown Report: " + new File(resultPath).getAbsolutePath());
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
