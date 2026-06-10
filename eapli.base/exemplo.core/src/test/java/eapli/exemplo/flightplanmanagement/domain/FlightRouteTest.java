package eapli.exemplo.flightplanmanagement.domain;

import eapli.exemplo.aircontrolarea.domain.AreaCode;
import eapli.exemplo.airportmanagement.domain.*;
import org.junit.Test;
import static org.junit.Assert.*;

public class FlightRouteTest {

    private static final RouteDesignator designator = new RouteDesignator("TP12");
    private static final Airport startAirport = new Airport(
            new IataCode("POR"),
            new IcaoCode("PORT"),
            new AirportLocation("Aeroporto", "Porto", new CountryCode("PT")),
            new Coordinates(40, -5),
            new Elevation(10),
            new AreaCode("EUR01"));

    private static final Airport endAirport = new Airport(
            new IataCode("PAR"),
            new IcaoCode("PART"),
            new AirportLocation("Aeroporto 2", "Porto", new CountryCode("PT")),
            new Coordinates(10, -20),
            new Elevation(15),
            new AreaCode("EUR01"));

    @Test
    public void ensureValidCreation()
    {
        FlightRoute route = new FlightRoute(designator, startAirport, endAirport);
        assertNotNull(route);
        assertEquals(designator, route.getDesignator());
        assertEquals(startAirport, route.getStartAirport());
        assertEquals(endAirport, route.getEndAirport());
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureInvalidDesignator()
    {
        new FlightRoute(null, startAirport, endAirport);
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureInvalidStartAirport()
    {
        new FlightRoute(designator, null, endAirport);
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureInvalidEndAirport()
    {
        new FlightRoute(designator, startAirport, null);
    }
}
