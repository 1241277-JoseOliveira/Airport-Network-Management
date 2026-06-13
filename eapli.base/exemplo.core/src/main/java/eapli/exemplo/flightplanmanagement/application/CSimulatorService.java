package eapli.exemplo.flightplanmanagement.application;

import eapli.exemplo.flightplanmanagement.domain.FlightPlan;
import eapli.exemplo.flightplanmanagement.domain.SimulationResult;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.concurrent.TimeUnit;

import java.util.List;

public class CSimulatorService {

    public SimulationResult simulate(FlightPlan flightPlan) throws IOException, InterruptedException {
        String designator = flightPlan.flightDesignator().value();
        String csvFileName = "flight_plan_" + designator + ".csv";
        String workingDir = System.getProperty("user.dir");
        Path csvFilePath = Paths.get(workingDir, csvFileName);

        try {
            // 1. Generate CSV
            FlightPlanCsvExporter exporter = new FlightPlanCsvExporter();
            String csvContent = exporter.export(flightPlan);
            Files.writeString(csvFilePath, csvContent);

            // Fetch Date and AreaCode
            String yearMonthStr = "UNKNOWN";
            if (!flightPlan.legs().isEmpty()) {
                java.time.LocalDateTime dt = flightPlan.legs().get(0).departure().dateTime();
                yearMonthStr = String.format("%04d-%02d", dt.getYear(), dt.getMonthValue());
            }

            String areaCodeStr = "UNKNOWN";
            if (!flightPlan.legs().isEmpty()) {
                String iata = flightPlan.legs().get(0).departure().airport().toString();
                eapli.exemplo.airportmanagement.repositories.AirportRepository repo = eapli.exemplo.infrastructure.persistence.PersistenceContext.repositories().airports();
                java.util.Optional<eapli.exemplo.airportmanagement.domain.Airport> optAir = repo.ofIdentity(new eapli.exemplo.airportmanagement.domain.IataCode(iata));
                if (optAir.isPresent()) {
                    areaCodeStr = optAir.get().areaCode().toString();
                }
            }

            // 2. Locate binary
            String defaultPath = "scomp/simulador_sprint3";
            Path possiblePath1 = Paths.get(workingDir, defaultPath);
            Path possiblePath2 = Paths.get(workingDir, "..", defaultPath).normalize();
            
            String resolvedPath = defaultPath;
            if (Files.exists(possiblePath1)) {
                resolvedPath = possiblePath1.toAbsolutePath().toString();
            } else if (Files.exists(possiblePath2)) {
                resolvedPath = possiblePath2.toAbsolutePath().toString();
            }
            
            String simulatorPath = System.getProperty("simulator.path", resolvedPath);

            // 3. Launch process
            ProcessBuilder pb = new ProcessBuilder(simulatorPath, "--report-date", yearMonthStr, "--report-area", areaCodeStr, csvFilePath.toString());
            pb.redirectErrorStream(true);
            pb.directory(new File(workingDir));
            Process process = pb.start();

            // 4. Wait
            boolean finished = process.waitFor(60, TimeUnit.SECONDS);
            if (!finished) {
                process.destroyForcibly();
                throw new IOException("Simulator process timed out after 60 seconds.");
            }

            // 5. Read report
            // Extract numerical flight ID as it's done in Exporter
            String digits = designator.replaceAll("[^0-9]", "");
            int flightId = digits.isEmpty() ? 0 : Integer.parseInt(digits);

            String reportFileName = "simulation_report_" + yearMonthStr + "_" + areaCodeStr + "_" + flightId + ".txt";
            Path reportPath = Paths.get(workingDir, reportFileName);
            
            String reportContent;
            if (Files.exists(reportPath)) {
                reportContent = Files.readString(reportPath);
            } else {
                // Fallback to old name or input stream if new file didn't generate
                Path oldPath = Paths.get(workingDir, "simulation_report.txt");
                if (Files.exists(oldPath)) {
                    reportContent = Files.readString(oldPath);
                } else {
                    reportContent = new String(process.getInputStream().readAllBytes());
                }
            }

            // 6. Return result
            return SimulationResult.from(reportContent);

        } finally {
            // 7. Cleanup
            Files.deleteIfExists(csvFilePath);
        }
    }

    public SimulationResult simulateBatch(List<FlightPlan> flightPlans) throws IOException, InterruptedException {
        String csvFileName = "batch_simulation_" + System.currentTimeMillis() + ".csv";
        String workingDir = System.getProperty("user.dir");
        Path csvFilePath = Paths.get(workingDir, csvFileName);

        try {
            // 1. Generate CSV
            FlightPlanCsvExporter exporter = new FlightPlanCsvExporter();
            String csvContent = exporter.exportBatch(flightPlans);
            Files.writeString(csvFilePath, csvContent);

            // 2. Locate binary
            String defaultPath = "scomp/simulador_sprint3";
            Path possiblePath1 = Paths.get(workingDir, defaultPath);
            Path possiblePath2 = Paths.get(workingDir, "..", defaultPath).normalize();
            
            String resolvedPath = defaultPath;
            if (Files.exists(possiblePath1)) {
                resolvedPath = possiblePath1.toAbsolutePath().toString();
            } else if (Files.exists(possiblePath2)) {
                resolvedPath = possiblePath2.toAbsolutePath().toString();
            }
            
            String simulatorPath = System.getProperty("simulator.path", resolvedPath);

            // 3. Launch process
            ProcessBuilder pb = new ProcessBuilder(simulatorPath, csvFilePath.toString());
            pb.redirectErrorStream(true);
            pb.directory(new File(workingDir));
            Process process = pb.start();

            // 4. Wait (give more time for batch - 120s)
            boolean finished = process.waitFor(120, TimeUnit.SECONDS);
            if (!finished) {
                process.destroyForcibly();
                throw new IOException("Simulator process timed out after 120 seconds.");
            }

            // 5. Read report
            Path reportPath = Paths.get(workingDir, "simulation_report.txt");
            String reportContent;
            if (Files.exists(reportPath)) {
                reportContent = Files.readString(reportPath);
            } else {
                reportContent = new String(process.getInputStream().readAllBytes());
            }

            // 6. Return result
            return SimulationResult.from(reportContent);

        } finally {
            // 7. Cleanup
            Files.deleteIfExists(csvFilePath);
        }
    }
}
