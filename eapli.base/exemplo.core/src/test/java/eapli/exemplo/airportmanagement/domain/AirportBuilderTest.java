package eapli.exemplo.airportmanagement.domain;

import eapli.exemplo.aircontrolarea.domain.AreaCode;
import org.junit.Test;

import static org.junit.Assert.*;

public class AirportBuilderTest {

    @Test
    public void ensureBuilderCreatesValidAirport() {
        final Airport airport = new AirportBuilder()
                .withIataCode("OPO")
                .withIcaoCode("LPPR")
                .withLocation("Francisco Sá Carneiro", "Porto", "PT")
                .withCoordinates(41.2481, -8.6813)
                .withElevation(69.0)
                .withAreaCode(new AreaCode("EUR01"))
                .build();

        assertEquals("OPO", airport.identity().toString());
        assertEquals("LPPR", airport.icaoCode().toString());
        assertEquals("EUR01", airport.areaCode().toString());
        assertEquals("Francisco Sá Carneiro", airport.location().airportName());
        assertEquals(41.2481, airport.coordinates().latitude(), 0.0001);
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureBuilderRejectsInvalidIataCode() {
        new AirportBuilder()
                .withIataCode("INVALID")
                .withIcaoCode("LPPR")
                .withLocation("Airport", "Porto", "PT")
                .withCoordinates(41.0, -8.0)
                .withElevation(69.0)
                .withAreaCode(new AreaCode("EUR01"))
                .build();
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureBuilderRejectsInvalidElevation() {
        new AirportBuilder()
                .withIataCode("OPO")
                .withIcaoCode("LPPR")
                .withLocation("Airport", "Porto", "PT")
                .withCoordinates(41.0, -8.0)
                .withElevation(-1000.0)
                .withAreaCode(new AreaCode("EUR01"))
                .build();
    }
}
