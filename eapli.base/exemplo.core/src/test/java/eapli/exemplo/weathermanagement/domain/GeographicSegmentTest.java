package eapli.exemplo.weathermanagement.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link GeographicSegment}.
 */
class GeographicSegmentTest {

    // -------------------------------------------------------------------------
    // Valid creation
    // -------------------------------------------------------------------------

    @Test
    void ensureValidSegment() {
        // Arrange + Act
        final GeographicSegment seg = new GeographicSegment(43.8, -9.8, 40.2, -7.9);

        // Assert
        assertEquals(43.8, seg.startLat(), 0.0001);
        assertEquals(-9.8, seg.startLon(), 0.0001);
        assertEquals(40.2, seg.endLat(),   0.0001);
        assertEquals(-7.9, seg.endLon(),   0.0001);
    }

    // -------------------------------------------------------------------------
    // Latitude validation
    // -------------------------------------------------------------------------

    @Test
    void ensureLatOutOfRangeIsRejected() {
        // Arrange + Act + Assert
        assertThrows(IllegalArgumentException.class,
                () -> new GeographicSegment(91.0, 0.0, 40.0, 10.0));
    }

    @Test
    void ensureNegativeLatOutOfRangeIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> new GeographicSegment(-91.0, 0.0, 40.0, 10.0));
    }

    // -------------------------------------------------------------------------
    // Longitude validation
    // -------------------------------------------------------------------------

    @Test
    void ensureLonOutOfRangeIsRejected() {
        // Arrange + Act + Assert
        assertThrows(IllegalArgumentException.class,
                () -> new GeographicSegment(40.0, 181.0, 45.0, 10.0));
    }

    @Test
    void ensureNegativeLonOutOfRangeIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> new GeographicSegment(40.0, -181.0, 45.0, 10.0));
    }

    // -------------------------------------------------------------------------
    // Start == End validation
    // -------------------------------------------------------------------------

    @Test
    void ensureStartEqualsEndIsRejected() {
        // Arrange + Act + Assert
        assertThrows(IllegalArgumentException.class,
                () -> new GeographicSegment(40.0, 10.0, 40.0, 10.0));
    }

    // -------------------------------------------------------------------------
    // equals / hashCode
    // -------------------------------------------------------------------------

    @Test
    void ensureEqualSegmentsAreEqual() {
        // Arrange
        final GeographicSegment a = new GeographicSegment(43.8, -9.8, 40.2, -7.9);
        final GeographicSegment b = new GeographicSegment(43.8, -9.8, 40.2, -7.9);

        // Assert
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    void ensureDifferentSegmentsAreNotEqual() {
        // Arrange
        final GeographicSegment a = new GeographicSegment(43.8, -9.8, 40.2, -7.9);
        final GeographicSegment b = new GeographicSegment(43.8, -9.8, 41.0, -7.9);

        // Assert
        assertNotEquals(a, b);
    }
}
