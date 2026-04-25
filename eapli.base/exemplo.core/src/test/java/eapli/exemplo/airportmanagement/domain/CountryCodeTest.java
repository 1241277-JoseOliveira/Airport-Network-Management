package eapli.exemplo.airportmanagement.domain;

import static org.junit.Assert.*;
import org.junit.Test;

public class CountryCodeTest {

    // === VALID CONSTRUCTION ===

    @Test
    public void ensureValidCountryCodeIsCreated() {
        final CountryCode code = new CountryCode("PT");
        assertEquals("PT", code.toString());
    }

    @Test
    public void ensureCountryCodeIsUppercased() {
        final CountryCode code = new CountryCode("pt");
        assertEquals("PT", code.toString());
    }

    // === INVALID CONSTRUCTION ===

    @Test(expected = IllegalArgumentException.class)
    public void ensureCountryCodeCannotBeNull() {
        new CountryCode(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureCountryCodeCannotBeOneLetter() {
        new CountryCode("P");
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureCountryCodeCannotBeThreeLetters() {
        new CountryCode("PRT");
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureCountryCodeCannotBeEmpty() {
        new CountryCode("");
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureCountryCodeCannotContainDigits() {
        new CountryCode("P1");
    }

    // === EQUALS & HASHCODE ===

    @Test
    public void ensureEqualCountryCodesAreEqual() {
        final CountryCode code1 = new CountryCode("PT");
        final CountryCode code2 = new CountryCode("PT");
        assertEquals(code1, code2);
    }

    @Test
    public void ensureDifferentCaseCountryCodesAreEqual() {
        final CountryCode code1 = new CountryCode("PT");
        final CountryCode code2 = new CountryCode("pt");
        assertEquals(code1, code2);
    }

    @Test
    public void ensureDifferentCountryCodesAreNotEqual() {
        final CountryCode code1 = new CountryCode("PT");
        final CountryCode code2 = new CountryCode("ES");
        assertNotEquals(code1, code2);
    }

    @Test
    public void ensureHashCodeIsConsistent() {
        final CountryCode code1 = new CountryCode("PT");
        final CountryCode code2 = new CountryCode("PT");
        assertEquals(code1.hashCode(), code2.hashCode());
    }
}
