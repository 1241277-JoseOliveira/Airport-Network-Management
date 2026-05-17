package eapli.exemplo.aircontrolarea.domain;

import eapli.exemplo.airportmanagement.domain.Coordinates;
import org.junit.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;

public class GeographicBoundaryTest {

    private static final List<Coordinates> EUR01_RECTANGLE = Arrays.asList(
            new Coordinates(30.0, -20.0),
            new Coordinates(50.0, -20.0),
            new Coordinates(50.0, 10.0),
            new Coordinates(30.0, 10.0));

    @Test
    public void ensurePointInsideRectangleIsContained() {
        final GeographicBoundary boundary = new GeographicBoundary(EUR01_RECTANGLE);
        assertTrue(boundary.contains(new Coordinates(41.2481, -8.6813)));
    }

    @Test
    public void ensurePointOutsideRectangleIsNotContained() {
        final GeographicBoundary boundary = new GeographicBoundary(EUR01_RECTANGLE);
        assertFalse(boundary.contains(new Coordinates(60.0, 0.0)));
    }

    @Test
    public void ensurePointInsideTriangleIsContained() {
        final List<Coordinates> triangle = Arrays.asList(
                new Coordinates(40.0, -8.0),
                new Coordinates(41.0, -8.0),
                new Coordinates(40.5, -7.0));
        final GeographicBoundary boundary = new GeographicBoundary(triangle);
        assertTrue(boundary.contains(new Coordinates(40.5, -7.5)));
    }

    @Test
    public void ensurePointOutsideTriangleIsNotContained() {
        final List<Coordinates> triangle = Arrays.asList(
                new Coordinates(40.0, -8.0),
                new Coordinates(41.0, -8.0),
                new Coordinates(40.5, -7.0));
        final GeographicBoundary boundary = new GeographicBoundary(triangle);
        assertFalse(boundary.contains(new Coordinates(41.2481, -8.6813)));
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureBoundaryMustHaveAtLeastThreeVertices() {
        new GeographicBoundary(Arrays.asList(
                new Coordinates(40.0, -8.0),
                new Coordinates(41.0, -8.0)));
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureBoundaryCannotBeNull() {
        new GeographicBoundary(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensurePointCannotBeNull() {
        new GeographicBoundary(EUR01_RECTANGLE).contains(null);
    }

    @Test
    public void ensureVerticesAreImmutable() {
        final GeographicBoundary boundary = new GeographicBoundary(EUR01_RECTANGLE);
        try {
            boundary.vertices().add(new Coordinates(0, 0));
            fail("Deveria lançar UnsupportedOperationException");
        } catch (UnsupportedOperationException e) {
            // esperado
        }
    }
}
