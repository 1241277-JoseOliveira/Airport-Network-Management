package eapli.exemplo.airportmanagement.domain;

import org.junit.Test;

import static org.junit.Assert.*;

public class ElevationTest {

    @Test
    public void ensureValidElevationIsCreated() {
        final Elevation elevation = new Elevation(69.0);
        assertEquals(69.0, elevation.meters(), 0.0001);
    }

    @Test
    public void ensureMinimumElevationBoundaryIsAccepted() {
        final Elevation elevation = new Elevation(-500.0);
        assertEquals(-500.0, elevation.meters(), 0.0001);
    }

    @Test
    public void ensureMaximumElevationBoundaryIsAccepted() {
        final Elevation elevation = new Elevation(9000.0);
        assertEquals(9000.0, elevation.meters(), 0.0001);
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureElevationBelowMinimumIsRejected() {
        new Elevation(-501.0);
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureElevationAboveMaximumIsRejected() {
        new Elevation(9001.0);
    }

    @Test
    public void ensureEqualElevationsAreEqual() {
        final Elevation e1 = new Elevation(114.0);
        final Elevation e2 = new Elevation(114.0);
        assertEquals(e1, e2);
        assertEquals(e1.hashCode(), e2.hashCode());
    }

    @Test
    public void ensureDifferentElevationsAreNotEqual() {
        assertNotEquals(new Elevation(69.0), new Elevation(114.0));
    }
}
