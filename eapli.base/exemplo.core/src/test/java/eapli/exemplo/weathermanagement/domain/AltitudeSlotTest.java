package eapli.exemplo.weathermanagement.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link AltitudeSlot}.
 */
class AltitudeSlotTest {

    // -------------------------------------------------------------------------
    // Valid creation
    // -------------------------------------------------------------------------

    @Test
    void ensureValidSlot() {
        // Arrange + Act
        final AltitudeSlot slot = new AltitudeSlot(0, 1000);

        // Assert
        assertEquals(0,    slot.minFeet());
        assertEquals(1000, slot.maxFeet());
    }

    @Test
    void ensureNonZeroMinIsAccepted() {
        // Arrange + Act
        final AltitudeSlot slot = new AltitudeSlot(500, 2000);

        // Assert
        assertEquals(500,  slot.minFeet());
        assertEquals(2000, slot.maxFeet());
    }

    // -------------------------------------------------------------------------
    // Validation failures
    // -------------------------------------------------------------------------

    @Test
    void ensureMinNegativeIsRejected() {
        // Arrange + Act + Assert
        assertThrows(IllegalArgumentException.class,
                () -> new AltitudeSlot(-1, 1000));
    }

    @Test
    void ensureMaxNotGreaterThanMinIsRejected() {
        // Arrange + Act + Assert
        assertThrows(IllegalArgumentException.class,
                () -> new AltitudeSlot(1000, 1000));
    }

    @Test
    void ensureMaxLessThanMinIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> new AltitudeSlot(2000, 500));
    }

    // -------------------------------------------------------------------------
    // equals / hashCode
    // -------------------------------------------------------------------------

    @Test
    void ensureEqualSlotsAreEqual() {
        // Arrange
        final AltitudeSlot a = new AltitudeSlot(0, 1000);
        final AltitudeSlot b = new AltitudeSlot(0, 1000);

        // Assert
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    void ensureDifferentSlotsAreNotEqual() {
        // Arrange
        final AltitudeSlot a = new AltitudeSlot(0, 1000);
        final AltitudeSlot b = new AltitudeSlot(0, 2000);

        // Assert
        assertNotEquals(a, b);
    }
}
