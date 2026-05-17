package eapli.exemplo.aircraftmanagement.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PowerTest {

    @Test
    void ensureValidPowerIsAccepted() {
        Power power = new Power(130.0);
        assertEquals(130.0, power.value(), 0.001);
    }

    @Test
    void ensureZeroPowerIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Power(0));
    }

    @Test
    void ensureNegativePowerIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Power(-10.5));
    }

    @Test
    void ensureSamePowerValuesAreEqual() {
        Power a = new Power(130.0);
        Power b = new Power(130.0);
        assertEquals(a, b);
    }

    @Test
    void ensureDifferentPowerValuesAreNotEqual() {
        Power a = new Power(130.0);
        Power b = new Power(200.0);
        assertNotEquals(a, b);
    }
}
