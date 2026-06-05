package eapli.exemplo.airportmanagement.domain;

import static org.junit.Assert.*;
import org.junit.Test;

public class IataCodeTest {

    // === VALID CONSTRUCTION ===

    @Test
    public void ensureValidIataCodeIsCreated() {
        final IataCode code = new IataCode("OPO");
        assertEquals("OPO", code.toString());
    }

    @Test
    public void ensureIataCodeIsUppercased() {
        final IataCode code = new IataCode("opo");
        assertEquals("OPO", code.toString());
    }

    @Test
    public void ensureMixedCaseIataCodeIsUppercased() {
        final IataCode code = new IataCode("oPo");
        assertEquals("OPO", code.toString());
    }

    @Test
    public void ensureValidIcaoFourLetterCodeIsCreated() {
        // ICAO codes (4 letters) are now accepted after Correcção 1
        final IataCode code = new IataCode("LPPT");
        assertEquals("LPPT", code.toString());
    }

    @Test
    public void ensureValidIcaoCodeIsUppercased() {
        final IataCode code = new IataCode("lppr");
        assertEquals("LPPR", code.toString());
    }

    // === INVALID CONSTRUCTION ===

    @Test(expected = IllegalArgumentException.class)
    public void ensureIataCodeCannotBeNull() {
        new IataCode(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureIataCodeCannotBeTwoLetters() {
        new IataCode("OP");
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureIataCodeCannotBeFiveLetters() {
        // 5 letters are still invalid; only 3 or 4 are accepted
        new IataCode("OPOOO");
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureIataCodeCannotBeEmpty() {
        new IataCode("");
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureIataCodeCannotContainDigits() {
        new IataCode("O1O");
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureIataCodeCannotContainSpaces() {
        new IataCode("O O");
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureIataCodeCannotContainSpecialChars() {
        new IataCode("O-O");
    }

    // === EQUALS & HASHCODE ===

    @Test
    public void ensureEqualIataCodesAreEqual() {
        final IataCode code1 = new IataCode("OPO");
        final IataCode code2 = new IataCode("OPO");
        assertEquals(code1, code2);
    }

    @Test
    public void ensureDifferentCaseIataCodesAreEqual() {
        final IataCode code1 = new IataCode("OPO");
        final IataCode code2 = new IataCode("opo");
        assertEquals(code1, code2);
    }

    @Test
    public void ensureDifferentIataCodesAreNotEqual() {
        final IataCode code1 = new IataCode("OPO");
        final IataCode code2 = new IataCode("LIS");
        assertNotEquals(code1, code2);
    }

    @Test
    public void ensureHashCodeIsConsistent() {
        final IataCode code1 = new IataCode("OPO");
        final IataCode code2 = new IataCode("OPO");
        assertEquals(code1.hashCode(), code2.hashCode());
    }

    @Test
    public void ensureIataCodeNotEqualToNull() {
        final IataCode code = new IataCode("OPO");
        assertNotEquals(code, null);
    }

    @Test
    public void ensureIataCodeNotEqualToDifferentType() {
        final IataCode code = new IataCode("OPO");
        assertNotEquals(code, "OPO");
    }

    // === COMPARABLE ===

    @Test
    public void ensureCompareToWorksCorrectly() {
        final IataCode code1 = new IataCode("AAA");
        final IataCode code2 = new IataCode("ZZZ");
        assertTrue(code1.compareTo(code2) < 0);
    }

    @Test
    public void ensureCompareToEqualCodesReturnsZero() {
        final IataCode code1 = new IataCode("OPO");
        final IataCode code2 = new IataCode("OPO");
        assertEquals(0, code1.compareTo(code2));
    }
}
