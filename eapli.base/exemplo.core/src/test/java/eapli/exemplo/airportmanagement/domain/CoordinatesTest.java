package eapli.exemplo.airportmanagement.domain;

import static org.junit.Assert.*;
import org.junit.Test;

public class CoordinatesTest {

    // === VALID CONSTRUCTION ===

    @Test
    public void ensureValidCoordinatesAreCreated() {
        final Coordinates coords = new Coordinates(41.2481, -8.6813);
        assertEquals(41.2481, coords.latitude(), 0.0001);
        assertEquals(-8.6813, coords.longitude(), 0.0001);
    }

    @Test
    public void ensureBoundaryLatitudesAreValid() {
        // Min latitude
        final Coordinates north = new Coordinates(-90.0, 0.0);
        assertEquals(-90.0, north.latitude(), 0.0001);

        // Max latitude
        final Coordinates south = new Coordinates(90.0, 0.0);
        assertEquals(90.0, south.latitude(), 0.0001);
    }

    @Test
    public void ensureBoundaryLongitudesAreValid() {
        // Min longitude
        final Coordinates west = new Coordinates(0.0, -180.0);
        assertEquals(-180.0, west.longitude(), 0.0001);

        // Max longitude
        final Coordinates east = new Coordinates(0.0, 180.0);
        assertEquals(180.0, east.longitude(), 0.0001);
    }

    @Test
    public void ensureZeroCoordinatesAreValid() {
        final Coordinates zero = new Coordinates(0.0, 0.0);
        assertEquals(0.0, zero.latitude(), 0.0001);
        assertEquals(0.0, zero.longitude(), 0.0001);
    }

    // === INVALID CONSTRUCTION ===

    @Test(expected = IllegalArgumentException.class)
    public void ensureLatitudeCannotBeBelowMinus90() {
        new Coordinates(-90.1, 0.0);
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureLatitudeCannotBeAbove90() {
        new Coordinates(90.1, 0.0);
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureLongitudeCannotBeBelowMinus180() {
        new Coordinates(0.0, -180.1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureLongitudeCannotBeAbove180() {
        new Coordinates(0.0, 180.1);
    }

    // === EQUALS & HASHCODE ===

    @Test
    public void ensureEqualCoordinatesAreEqual() {
        final Coordinates coords1 = new Coordinates(41.2481, -8.6813);
        final Coordinates coords2 = new Coordinates(41.2481, -8.6813);
        assertEquals(coords1, coords2);
    }

    @Test
    public void ensureDifferentCoordinatesAreNotEqual() {
        final Coordinates coords1 = new Coordinates(41.2481, -8.6813);
        final Coordinates coords2 = new Coordinates(38.7742, -9.1342);
        assertNotEquals(coords1, coords2);
    }

    @Test
    public void ensureHashCodeIsConsistent() {
        final Coordinates coords1 = new Coordinates(41.2481, -8.6813);
        final Coordinates coords2 = new Coordinates(41.2481, -8.6813);
        assertEquals(coords1.hashCode(), coords2.hashCode());
    }
}
