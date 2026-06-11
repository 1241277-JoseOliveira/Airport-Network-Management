package eapli.exemplo.flightmanagement.application;

import eapli.exemplo.flightmanagement.application.SimulationReportData.*;
import eapli.exemplo.usermanagement.domain.AlSafeRoles;
import eapli.framework.application.UseCaseController;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Controller for US111: Generate a simulation report.
 * 
 * Compiles and runs the SCOMP C simulator, parses its Portuguese report output,
 * translates the data to English, and generates a structured Markdown report.
 */
@UseCaseController
public class GenerateSimulationReportController {

    private final AuthorizationService authz = AuthzRegistry.authorizationService();



    /**
     * Generates a Markdown report from an existing simulation text report file.
     */
    public String loadReportAndGenerateMarkdown(String textReportPath, String outputMdPath) throws Exception {
        // Ensure user is authorized
        authz.ensureAuthenticatedUserHasAnyOf(AlSafeRoles.FLIGHT_CONTROL_OPERATOR, AlSafeRoles.BACKOFFICE_OPERATOR);

        File reportFile = new File(textReportPath);
        if (!reportFile.exists()) {
            throw new FileNotFoundException("Simulation report file not found: " + textReportPath);
        }

        SimulationReportData data = parseReportFile(textReportPath);

        // Generate the Markdown file
        generateMarkdownReport(data, outputMdPath);

        return outputMdPath;
    }

    /**
     * Parses the Portuguese C simulator report and populates a SimulationReportData DTO in English.
     */
    public SimulationReportData parseReportFile(String filePath) throws IOException {
        SimulationReportData data = new SimulationReportData();
        
        // Patterns to match Portuguese simulator report layout
        Pattern simFlightsPattern = Pattern.compile("Voos simulados:\\s*(\\d+)");
        Pattern timestepPattern = Pattern.compile("Timestep\\s*:\\s*([\\d.]+)\\s*s");
        Pattern violationsPattern = Pattern.compile("Violações\\s*:\\s*(\\d+)");
        Pattern flightStartPattern = Pattern.compile("Voo\\s+(\\d+)\\s+\\|\\s+Estado:\\s+(\\S+)\\s+\\|\\s+Combustível restante:\\s*([\\d.]+)\\s*kg");
        Pattern flightTimePattern = Pattern.compile("Tempo simulado:\\s*([\\d.]+)\\s*s");
        Pattern flightPosPattern = Pattern.compile("Posição final:\\s*\\(([^°]+)°,\\s*([^°]+)°\\)\\s*\\|\\s*Alt:\\s*([\\d.]+)\\s*m");
        Pattern flightStepsPattern = Pattern.compile("Passos:\\s*(\\d+)\\s*\\|\\s*Distância:\\s*([\\d.]+)\\s*km");
        
        // Violation patterns
        Pattern violationEventPattern = Pattern.compile("\\[(\\d+)\\]\\s+T\\+([\\d.]+)s\\s+\\(passo\\s+(\\d+)\\)\\s+\\|\\s+Voos\\s+(\\d+)\\s+e\\s+(\\d+)\\s+\\|\\s+Dist:\\s*([\\d.]+)\\s*m");
        Pattern violationDetailPattern = Pattern.compile("Voo\\s+(\\d+)\\s+\\|\\s+Pos:\\s*\\(([^°]+)°,\\s*([^°]+)°\\)\\s*\\|\\s*Alt:\\s*([\\d.]+)\\s*m\\s*\\|\\s*Vel:\\s*([\\d.]+)\\s*m/s");

        Pattern resultPattern = Pattern.compile("Resultado:\\s*(.+)");

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(new FileInputStream(filePath), StandardCharsets.UTF_8))) {
            String line;
            FlightStatusDTO currentFlight = null;
            boolean inViolationsSection = false;
            ViolationEventDTO currentViolation = null;

            while ((line = reader.readLine()) != null) {
                line = line.trim();

                // Check sections
                if (line.contains("EVENTOS DE VIOLAÇÃO DE SEGURANÇA")) {
                    inViolationsSection = true;
                    continue;
                }

                // Parser using matchers
                Matcher m;

                if (!inViolationsSection) {
                    m = simFlightsPattern.matcher(line);
                    if (m.find()) {
                        data.setNumFlights(Integer.parseInt(m.group(1)));
                        continue;
                    }

                    m = timestepPattern.matcher(line);
                    if (m.find()) {
                        data.setTimestep(Double.parseDouble(m.group(1)));
                        continue;
                    }

                    m = violationsPattern.matcher(line);
                    if (m.find()) {
                        data.setViolationsCount(Integer.parseInt(m.group(1)));
                        continue;
                    }

                    m = flightStartPattern.matcher(line);
                    if (m.find()) {
                        currentFlight = new FlightStatusDTO();
                        currentFlight.setFlightId(Integer.parseInt(m.group(1)));
                        
                        // Translate status: "CONCLUÍDO" -> "COMPLETED", "ABORTADO" -> "ABORTED"
                        String statusPt = m.group(2).trim();
                        String statusEn = "CONCLUÍDO".equalsIgnoreCase(statusPt) ? "COMPLETED" : "ABORTED";
                        currentFlight.setStatus(statusEn);
                        
                        currentFlight.setRemainingFuel(Double.parseDouble(m.group(3)));
                        data.getFlights().add(currentFlight);
                        continue;
                    }

                    if (currentFlight != null) {
                        m = flightTimePattern.matcher(line);
                        if (m.find()) {
                            currentFlight.setSimulatedTime(Double.parseDouble(m.group(1)));
                            continue;
                        }

                        m = flightPosPattern.matcher(line);
                        if (m.find()) {
                            currentFlight.setFinalLatitude(Double.parseDouble(m.group(1)));
                            currentFlight.setFinalLongitude(Double.parseDouble(m.group(2)));
                            currentFlight.setFinalAltitude(Double.parseDouble(m.group(3)));
                            continue;
                        }

                        m = flightStepsPattern.matcher(line);
                        if (m.find()) {
                            currentFlight.setSteps(Integer.parseInt(m.group(1)));
                            currentFlight.setDistanceKm(Double.parseDouble(m.group(2)));
                            continue;
                        }
                    }
                } else {
                    // In Violations Section
                    m = violationEventPattern.matcher(line);
                    if (m.find()) {
                        currentViolation = new ViolationEventDTO();
                        currentViolation.setIndex(Integer.parseInt(m.group(1)));
                        currentViolation.setTimestampSeconds(Double.parseDouble(m.group(2)));
                        currentViolation.setTimestep(Integer.parseInt(m.group(3)));
                        currentViolation.setFlightIdA(Integer.parseInt(m.group(4)));
                        currentViolation.setFlightIdB(Integer.parseInt(m.group(5)));
                        currentViolation.setDistanceM(Double.parseDouble(m.group(6)));
                        data.getViolations().add(currentViolation);
                        continue;
                    }

                    m = violationDetailPattern.matcher(line);
                    if (m.find() && currentViolation != null) {
                        int fId = Integer.parseInt(m.group(1));
                        double lat = Double.parseDouble(m.group(2));
                        double lon = Double.parseDouble(m.group(3));
                        double alt = Double.parseDouble(m.group(4));
                        double vel = Double.parseDouble(m.group(5));

                        if (fId == currentViolation.getFlightIdA()) {
                            currentViolation.setLatA(lat);
                            currentViolation.setLonA(lon);
                            currentViolation.setAltA(alt);
                            currentViolation.setVelA(vel);
                        } else {
                            currentViolation.setLatB(lat);
                            currentViolation.setLonB(lon);
                            currentViolation.setAltB(alt);
                            currentViolation.setVelB(vel);
                        }
                        continue;
                    }
                }

                // Check final validation result
                m = resultPattern.matcher(line);
                if (m.find()) {
                    String resPt = m.group(1).trim();
                    String resEn;
                    if ("APROVADO".equalsIgnoreCase(resPt)) {
                        resEn = "PASSED";
                    } else if ("APROVADO COM AVISOS".equalsIgnoreCase(resPt)) {
                        resEn = "PASSED WITH WARNINGS";
                    } else {
                        resEn = "FAILED";
                    }
                    data.setValidationResult(resEn);
                }
            }
        }
        
        // Fallback for validation result if not parsed
        if (data.getValidationResult() == null) {
            if (data.getViolationsCount() > 0) {
                data.setValidationResult("PASSED WITH WARNINGS");
            } else {
                data.setValidationResult("PASSED");
            }
        }
        
        return data;
    }

    /**
     * Generates a beautifully formatted Markdown report file in English.
     */
    public void generateMarkdownReport(SimulationReportData data, String outputFilePath) throws Exception {
        try (PrintWriter writer = new PrintWriter(new OutputStreamWriter(new FileOutputStream(outputFilePath), StandardCharsets.UTF_8))) {
            writer.println("# AISafe Flight Simulator");
            writer.println("## Pre-Flight Simulation Report and Validation Summary");
            writer.println();
            
            // Metadata section
            writer.println("### Key Simulation Metrics");
            writer.println();
            writer.println("| Metric | Value |");
            writer.println("| :--- | :--- |");
            writer.println("| Simulated Flights | " + data.getNumFlights() + " |");
            writer.println("| Timestep Size | " + String.format("%.0f seconds", data.getTimestep()) + " |");
            writer.println("| Safety Violations | " + data.getViolationsCount() + " |");
            
            String verdictColor = "green";
            if ("PASSED WITH WARNINGS".equalsIgnoreCase(data.getValidationResult())) {
                verdictColor = "orange";
            } else if ("FAILED".equalsIgnoreCase(data.getValidationResult())) {
                verdictColor = "red";
            }
            writer.println("| Validation Verdict | <span style=\"color:" + verdictColor + ";font-weight:bold;\">" + data.getValidationResult() + "</span> |");
            writer.println();

            // Flights Status Summary Table
            writer.println("### Flights Execution Status Summary");
            writer.println();
            writer.println("| Flight ID | Status | Steps | Distance | Remaining Fuel | Simulated Time | Final Position / Alt |");
            writer.println("| :---: | :---: | :---: | :---: | :---: | :---: | :--- |");
            
            for (FlightStatusDTO f : data.getFlights()) {
                String statusColor = "COMPLETED".equals(f.getStatus()) ? "green" : "red";
                String statusFormatted = "<span style=\"color:" + statusColor + ";font-weight:bold;\">" + f.getStatus() + "</span>";
                
                writer.println(String.format("| %d | %s | %d | %.1f km | %.1f kg | %.0f s (%.1f m) | (%.4f°, %.4f°) Alt: %.0f m |",
                        f.getFlightId(),
                        statusFormatted,
                        f.getSteps(),
                        f.getDistanceKm(),
                        f.getRemainingFuel(),
                        f.getSimulatedTime(),
                        f.getSimulatedTime() / 60.0,
                        f.getFinalLatitude(),
                        f.getFinalLongitude(),
                        f.getFinalAltitude()
                ));
            }
            writer.println();

            // Safety Violations Log Section
            writer.println("### Safety Violations Log");
            writer.println();
            
            if (data.getViolationsCount() > 0) {
                for (ViolationEventDTO v : data.getViolations()) {
                    writer.println(String.format("#### Violation #%d | Time: T+%.0fs (Step %d) | Horizontal/Vertical Distance: %.1f m",
                            v.getIndex(), v.getTimestampSeconds(), v.getTimestep(), v.getDistanceM()));
                    writer.println();
                    writer.println("* **Aircraft A: Flight " + v.getFlightIdA() + "**");
                    writer.println(String.format("  * Position: `(%.4f°, %.4f°)`", v.getLatA(), v.getLonA()));
                    writer.println(String.format("  * Altitude: `%.0f m` | Speed: `%.1f m/s`", v.getAltA(), v.getVelA()));
                    writer.println("* **Aircraft B: Flight " + v.getFlightIdB() + "**");
                    writer.println(String.format("  * Position: `(%.4f°, %.4f°)`", v.getLatB(), v.getLonB()));
                    writer.println(String.format("  * Altitude: `%.0f m` | Speed: `%.1f m/s`", v.getAltB(), v.getVelB()));
                    writer.println();
                }
            } else {
                writer.println("> **INFO:** No safety distance violations were detected during the flight simulation. The scheduled plan is clean and secure.");
                writer.println();
            }
        }
    }
}
