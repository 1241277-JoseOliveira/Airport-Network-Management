package eapli.exemplo.flightplanmanagement.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SimulationResultTest {

    @Test
    void ensurePassedWhenZeroViolations() {
        String report = "[Simulador] Simulação concluída. Violações detectadas: 0";
        SimulationResult result = SimulationResult.from(report);

        assertTrue(result.passed());
        assertEquals(0, result.violationCount());
        assertEquals(report, result.rawReport());
    }

    @Test
    void ensureFailedWhenViolationsDetected() {
        String report = "[Simulador] Simulação concluída. Violações detectadas: 3";
        SimulationResult result = SimulationResult.from(report);

        assertFalse(result.passed());
        assertEquals(3, result.violationCount());
        assertEquals(report, result.rawReport());
    }

    @Test
    void ensureFailedWhenReportLineNotFound() {
        String report = "Algum report sem a linha de violacoes...";
        SimulationResult result = SimulationResult.from(report);

        assertFalse(result.passed());
        assertEquals(-1, result.violationCount());
        assertEquals(report, result.rawReport());
    }
}
