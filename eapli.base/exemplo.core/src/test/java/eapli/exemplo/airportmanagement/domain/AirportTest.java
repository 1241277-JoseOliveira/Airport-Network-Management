package eapli.exemplo.airportmanagement.domain;

import static org.junit.Assert.*;
import org.junit.Test;
import eapli.exemplo.aircontrolarea.domain.AreaCode;

public class AirportTest {


    private Airport buildValidAirport() {
        return new Airport(
                new IataCode("OPO"),
                new IcaoCode("LPPR"),
                new AirportLocation("Francisco Sá Carneiro", "Porto", new CountryCode("PT")),
                new Coordinates(41.2481, -8.6813), new Elevation(69.0), new AreaCode("EUR01")
        );
    }

    private Airport buildAnotherAirport() {
        return new Airport(
                new IataCode("LIS"),
                new IcaoCode("LPPT"),
                new AirportLocation("Humberto Delgado", "Lisboa", new CountryCode("PT")),
                new Coordinates(38.7742, -9.1342), new Elevation(114.0), new AreaCode("EUR02")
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
        assertEquals(69.0, airport.elevation().meters(), 0.0001);
    }

    @Test
    public void ensureAreaIsStored() {
        final Airport airport = buildValidAirport();
        assertNotNull(airport.areaCode());
        assertEquals("EUR01", airport.areaCode().toString());
    }

    @Test
    public void ensureAirportCanBeCreatedWithValidData() {
        final Airport airport = buildValidAirport();
        assertNotNull(airport);
        assertEquals("OPO", airport.identity().toString());
        assertEquals("LPPR", airport.icaoCode().toString());
        assertEquals("Francisco Sá Carneiro", airport.location().airportName());
        assertEquals(69.0, airport.elevation().meters(), 0.0001);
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
                new Coordinates(41.0, -8.0), new Elevation(69.0), new AreaCode("EUR01"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureAirportCannotHaveNullIcaoCode() {
        new Airport(new IataCode("OPO"), null,
                new AirportLocation("Airport", "Porto", new CountryCode("PT")),
                new Coordinates(41.0, -8.0), new Elevation(69.0), new AreaCode("EUR01"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureAirportCannotHaveNullLocation() {
        new Airport(new IataCode("OPO"), new IcaoCode("LPPR"),
                null,
                new Coordinates(41.0, -8.0), new Elevation(69.0), new AreaCode("EUR01"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureAirportCannotHaveNullCoordinates() {
        new Airport(new IataCode("OPO"), new IcaoCode("LPPR"),
                new AirportLocation("Airport", "Porto", new CountryCode("PT")),
                null, new Elevation(69.0), new AreaCode("EUR01"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureAirportCannotHaveNullElevation() {
        new Airport(new IataCode("OPO"), new IcaoCode("LPPR"),
                new AirportLocation("Airport", "Porto", new CountryCode("PT")),
                new Coordinates(41.0, -8.0), null, new AreaCode("EUR01"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureAirportCannotHaveNullAirControlArea() {
        new Airport(new IataCode("OPO"), new IcaoCode("LPPR"),
                new AirportLocation("Airport", "Porto", new CountryCode("PT")),
                new Coordinates(41.0, -8.0), new Elevation(69.0), null);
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
