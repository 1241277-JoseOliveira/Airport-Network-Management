package eapli.exemplo.aircraftmanagement.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EfficiencyTest {

    @Test
    void ensureValidEfficiencyIsAccepted() {
        Efficiency eff = new Efficiency(0.5);
        assertEquals(0.5, eff.value(), 0.001);
    }

    @Test
    void ensureZeroEfficiencyIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Efficiency(0));
    }

    @Test
    void ensureNegativeEfficiencyIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Efficiency(-0.5));
    }

    @Test
    void ensureSameEfficiencyValuesAreEqual() {
        Efficiency a = new Efficiency(0.5);
        Efficiency b = new Efficiency(0.5);
        assertEquals(a, b);
    }

    @Test
    void ensureDifferentEfficiencyValuesAreNotEqual() {
        Efficiency a = new Efficiency(0.5);
        Efficiency b = new Efficiency(0.8);
        assertNotEquals(a, b);
    }
}
