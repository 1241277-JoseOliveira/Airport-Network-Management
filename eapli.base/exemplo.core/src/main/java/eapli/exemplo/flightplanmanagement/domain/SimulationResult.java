package eapli.exemplo.flightplanmanagement.domain;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class SimulationResult {

    private final boolean passed;
    private final int violationCount;
    private final String rawReport;

    private SimulationResult(boolean passed, int violationCount, String rawReport) {
        this.passed = passed;
        this.violationCount = violationCount;
        this.rawReport = rawReport;
    }

    public boolean passed() {
        return passed;
    }

    public int violationCount() {
        return violationCount;
    }

    public String rawReport() {
        return rawReport;
    }

    public static SimulationResult from(String reportContent) {
        if (reportContent == null || reportContent.isBlank()) {
            return new SimulationResult(false, -1, "");
        }

        boolean hasSevereProblem = reportContent.matches("(?i).*\\b(collision detected|minimum separation violated|fuel exhausted|out of fuel|insufficient fuel reserves|stall detected|overspeed|structural failure limit exceeded|out of bounds|airspace violation)\\b.*");

        // Matches both "[Simulador] Simulação concluída. Violações detectadas: X" and " Violações     : X"
        Pattern pattern = Pattern.compile("Violações(?:\\s+detectadas)?\\s*:\\s*(\\d+)");
        Matcher matcher = pattern.matcher(reportContent);

        if (matcher.find()) {
            int violations = Integer.parseInt(matcher.group(1));
            return new SimulationResult(!hasSevereProblem && violations == 0, violations, reportContent);
        }

        // If no strict violations count is found but a severe problem was matched in the text
        if (hasSevereProblem) {
            return new SimulationResult(false, 1, reportContent);
        }

        // If the report doesn't contain the violations keyword and no severe problem matched,
        // it means the simulator output is unrecognizable (e.g. crashed). We must fail it.
        return new SimulationResult(false, -1, reportContent);
    }

    @Override
    public String toString() {
        if (violationCount == -1) {
            return "⚠️ Simulation result could not be determined.";
        } else if (passed) {
            return "✅ Simulation PASSED — No safety violations detected.";
        } else {
            return "❌ Simulation FAILED — " + violationCount + " safety violation(s) detected.";
        }
    }
}
