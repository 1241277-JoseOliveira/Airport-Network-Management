package eapli.exemplo.airportmanagement.domain;

import static org.junit.Assert.*;
import org.junit.Test;

public class AirportTest {

    // === Helper methods ===

    private Airport buildValidAirport() {
        return new Airport(
                new IataCode("OPO"),
                new IcaoCode("LPPR"),
                new AirportLocation("Francisco Sá Carneiro", "Porto", new CountryCode("PT")),
                new Coordinates(41.2481, -8.6813),
                69.0,
                "EUR01"
        );
    }

    private Airport buildAnotherAirport() {
        return new Airport(
                new IataCode("LIS"),
                new IcaoCode("LPPT"),
                new AirportLocation("Humberto Delgado", "Lisboa", new CountryCode("PT")),
                new Coordinates(38.7742, -9.1342),
                114.0,
                "EUR01"
        );
    }

    // === VALID CONSTRUCTION ===

    @Test
    public void ensureValidAirportIsCreated() {
        final Airport airport = buildValidAirport();
        assertNotNull(airport);
    }

    @Test
    public void ensureIdentityIsIataCode() {
        final Airport airport = buildValidAirport();
        assertEquals(new IataCode("OPO"), airport.identity());
    }

    @Test
    public void ensureIcaoCodeIsStored() {
        final Airport airport = buildValidAirport();
        assertEquals(new IcaoCode("LPPR"), airport.icaoCode());
    }

    @Test
    public void ensureElevationIsStored() {
        final Airport airport = buildValidAirport();
        assertEquals(69.0, airport.elevationMeters(), 0.0001);
    }

    @Test
    public void ensureAreaCodeIsStored() {
        final Airport airport = buildValidAirport();
        assertEquals("EUR01", airport.areaCode());
    }

    @Test
    public void ensureLocationInfoIsStored() {
        final Airport airport = buildValidAirport();
        assertNotNull(airport.location());
        assertEquals("Francisco Sá Carneiro", airport.location().airportName());
        assertEquals("Porto", airport.location().town());
    }

    @Test
    public void ensureCoordinatesAreStored() {
        final Airport airport = buildValidAirport();
        assertNotNull(airport.coordinates());
        assertEquals(41.2481, airport.coordinates().latitude(), 0.0001);
        assertEquals(-8.6813, airport.coordinates().longitude(), 0.0001);
    }

    // === INVALID CONSTRUCTION ===

    @Test(expected = IllegalArgumentException.class)
    public void ensureAirportCannotHaveNullIataCode() {
        new Airport(null, new IcaoCode("LPPR"),
                new AirportLocation("Airport", "Porto", new CountryCode("PT")),
                new Coordinates(41.0, -8.0), 69.0, "EUR01");
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureAirportCannotHaveNullIcaoCode() {
        new Airport(new IataCode("OPO"), null,
                new AirportLocation("Airport", "Porto", new CountryCode("PT")),
                new Coordinates(41.0, -8.0), 69.0, "EUR01");
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureAirportCannotHaveNullLocation() {
        new Airport(new IataCode("OPO"), new IcaoCode("LPPR"),
                null,
                new Coordinates(41.0, -8.0), 69.0, "EUR01");
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureAirportCannotHaveNullCoordinates() {
        new Airport(new IataCode("OPO"), new IcaoCode("LPPR"),
                new AirportLocation("Airport", "Porto", new CountryCode("PT")),
                null, 69.0, "EUR01");
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureAirportCannotHaveNullAreaCode() {
        new Airport(new IataCode("OPO"), new IcaoCode("LPPR"),
                new AirportLocation("Airport", "Porto", new CountryCode("PT")),
                new Coordinates(41.0, -8.0), 69.0, null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureAirportCannotHaveEmptyAreaCode() {
        new Airport(new IataCode("OPO"), new IcaoCode("LPPR"),
                new AirportLocation("Airport", "Porto", new CountryCode("PT")),
                new Coordinates(41.0, -8.0), 69.0, "");
    }

    // === IDENTITY / SAME-AS ===

    @Test
    public void ensureSameAirportIsSameAs() {
        final Airport airport = buildValidAirport();
        assertTrue(airport.sameAs(airport));
    }

    @Test
    public void ensureDifferentAirportsAreNotSameAs() {
        final Airport airport1 = buildValidAirport();
        final Airport airport2 = buildAnotherAirport();
        assertFalse(airport1.sameAs(airport2));
    }

    // === TO STRING ===

    @Test
    public void ensureToStringContainsIdentifiers() {
        final Airport airport = buildValidAirport();
        final String str = airport.toString();
        assertTrue(str.contains("OPO"));
        assertTrue(str.contains("LPPR"));
    }
}
