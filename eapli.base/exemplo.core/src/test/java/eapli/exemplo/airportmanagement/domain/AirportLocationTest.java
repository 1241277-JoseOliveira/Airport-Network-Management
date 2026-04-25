package eapli.exemplo.airportmanagement.domain;

import static org.junit.Assert.*;
import org.junit.Test;

public class AirportLocationTest {

    // === VALID CONSTRUCTION ===

    @Test
    public void ensureValidAirportLocationIsCreated() {
        final CountryCode pt = new CountryCode("PT");
        final AirportLocation loc = new AirportLocation("Francisco Sá Carneiro", "Porto", pt);
        assertEquals("Francisco Sá Carneiro", loc.airportName());
        assertEquals("Porto", loc.town());
        assertEquals(pt, loc.countryCode());
    }

    // === INVALID CONSTRUCTION ===

    @Test(expected = IllegalArgumentException.class)
    public void ensureNameCannotBeNull() {
        new AirportLocation(null, "Porto", new CountryCode("PT"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureNameCannotBeEmpty() {
        new AirportLocation("", "Porto", new CountryCode("PT"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureTownCannotBeNull() {
        new AirportLocation("Airport", null, new CountryCode("PT"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureTownCannotBeEmpty() {
        new AirportLocation("Airport", "", new CountryCode("PT"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureCountryCannotBeNull() {
        new AirportLocation("Airport", "Porto", null);
    }

    // === EQUALS & HASHCODE ===

    @Test
    public void ensureEqualLocationsAreEqual() {
        final CountryCode pt = new CountryCode("PT");
        final AirportLocation loc1 = new AirportLocation("Airport", "Porto", pt);
        final AirportLocation loc2 = new AirportLocation("Airport", "Porto", pt);
        assertEquals(loc1, loc2);
    }

    @Test
    public void ensureDifferentLocationsAreNotEqual() {
        final CountryCode pt = new CountryCode("PT");
        final AirportLocation loc1 = new AirportLocation("Airport A", "Porto", pt);
        final AirportLocation loc2 = new AirportLocation("Airport B", "Lisboa", pt);
        assertNotEquals(loc1, loc2);
    }

    @Test
    public void ensureHashCodeIsConsistent() {
        final CountryCode pt = new CountryCode("PT");
        final AirportLocation loc1 = new AirportLocation("Airport", "Porto", pt);
        final AirportLocation loc2 = new AirportLocation("Airport", "Porto", pt);
        assertEquals(loc1.hashCode(), loc2.hashCode());
    }

    // === TO STRING ===

    @Test
    public void ensureToStringContainsAllInfo() {
        final AirportLocation loc = new AirportLocation("Airport", "Porto", new CountryCode("PT"));
        final String str = loc.toString();
        assertTrue(str.contains("Airport"));
        assertTrue(str.contains("Porto"));
        assertTrue(str.contains("PT"));
    }
}
