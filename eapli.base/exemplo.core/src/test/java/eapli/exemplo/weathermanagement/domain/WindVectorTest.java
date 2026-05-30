package eapli.exemplo.weathermanagement.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link WindVector}.
 */
class WindVectorTest {

    // -------------------------------------------------------------------------
    // Valid creation
    // -------------------------------------------------------------------------

    @Test
    void ensureValidVector() {
        // Arrange + Act
        final WindVector vec = new WindVector(90.0, 25.0);

        // Assert
        assertEquals(90.0, vec.directionDeg(), 0.0001);
        assertEquals(25.0, vec.speedKnots(),   0.0001);
    }

    @Test
    void ensureZeroSpeedIsAccepted() {
        // Arrange + Act
        final WindVector vec = new WindVector(0.0, 0.0);

        // Assert
        assertEquals(0.0, vec.speedKnots(), 0.0001);
        assertEquals(0.0, vec.speedMs(),    0.0001);
    }

    @Test
    void ensureDirection360IsAccepted() {
        // Arrange + Act
        final WindVector vec = new WindVector(360.0, 10.0);

        // Assert
        assertEquals(360.0, vec.directionDeg(), 0.0001);
    }

    // -------------------------------------------------------------------------
    // Validation failures
    // -------------------------------------------------------------------------

    @Test
    void ensureDirectionOutOfRangeIsRejected() {
        // Arrange + Act + Assert
        assertThrows(IllegalArgumentException.class,
                () -> new WindVector(361.0, 10.0));
    }

    @Test
    void ensureNegativeDirectionIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> new WindVector(-1.0, 10.0));
    }

    @Test
    void ensureNegativeSpeedIsRejected() {
        // Arrange + Act + Assert
        assertThrows(IllegalArgumentException.class,
                () -> new WindVector(90.0, -1.0));
    }

    // -------------------------------------------------------------------------
    // speedMs() conversion
    // -------------------------------------------------------------------------

    @Test
    void ensureSpeedMsConversion() {
        // Arrange
        final WindVector vec = new WindVector(90.0, 25.0);

        // Act
        final double ms = vec.speedMs();

        // Assert — 25 knots * 0.514444 = 12.8611 m/s
        assertEquals(25.0 * 0.514444, ms, 0.001);
    }

    @Test
    void ensureSpeedMsConversionForFractionalKnots() {
        // Arrange
        final WindVector vec = new WindVector(90.0, 28.75);

        // Act + Assert
        assertEquals(28.75 * 0.514444, vec.speedMs(), 0.001);
    }

    // -------------------------------------------------------------------------
    // equals / hashCode
    // -------------------------------------------------------------------------

    @Test
    void ensureEqualVectorsAreEqual() {
        // Arrange
        final WindVector a = new WindVector(90.0, 25.0);
        final WindVector b = new WindVector(90.0, 25.0);

        // Assert
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    void ensureDifferentVectorsAreNotEqual() {
        // Arrange
        final WindVector a = new WindVector(90.0, 25.0);
        final WindVector b = new WindVector(180.0, 25.0);

        // Assert
        assertNotEquals(a, b);
    }
}
