package eapli.exemplo.airportmanagement.domain;

import static org.junit.Assert.*;
import org.junit.Test;

public class IcaoCodeTest {

    // === VALID CONSTRUCTION ===

    @Test
    public void ensureValidIcaoCodeIsCreated() {
        final IcaoCode code = new IcaoCode("LPPR");
        assertEquals("LPPR", code.toString());
    }

    @Test
    public void ensureIcaoCodeIsUppercased() {
        final IcaoCode code = new IcaoCode("lppr");
        assertEquals("LPPR", code.toString());
    }

    // === INVALID CONSTRUCTION ===

    @Test(expected = IllegalArgumentException.class)
    public void ensureIcaoCodeCannotBeNull() {
        new IcaoCode(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureIcaoCodeCannotBeThreeLetters() {
        new IcaoCode("LPP");
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureIcaoCodeCannotBeFiveLetters() {
        new IcaoCode("LPPRA");
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureIcaoCodeCannotBeEmpty() {
        new IcaoCode("");
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureIcaoCodeCannotContainDigits() {
        new IcaoCode("L1PR");
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureIcaoCodeCannotContainSpaces() {
        new IcaoCode("L PR");
    }

    // === EQUALS & HASHCODE ===

    @Test
    public void ensureEqualIcaoCodesAreEqual() {
        final IcaoCode code1 = new IcaoCode("LPPR");
        final IcaoCode code2 = new IcaoCode("LPPR");
        assertEquals(code1, code2);
    }

    @Test
    public void ensureDifferentCaseIcaoCodesAreEqual() {
        final IcaoCode code1 = new IcaoCode("LPPR");
        final IcaoCode code2 = new IcaoCode("lppr");
        assertEquals(code1, code2);
    }

    @Test
    public void ensureDifferentIcaoCodesAreNotEqual() {
        final IcaoCode code1 = new IcaoCode("LPPR");
        final IcaoCode code2 = new IcaoCode("LPPT");
        assertNotEquals(code1, code2);
    }

    @Test
    public void ensureHashCodeIsConsistent() {
        final IcaoCode code1 = new IcaoCode("LPPR");
        final IcaoCode code2 = new IcaoCode("LPPR");
        assertEquals(code1.hashCode(), code2.hashCode());
    }

    @Test
    public void ensureIcaoCodeNotEqualToNull() {
        final IcaoCode code = new IcaoCode("LPPR");
        assertNotEquals(code, null);
    }

    @Test
    public void ensureIcaoCodeNotEqualToDifferentType() {
        final IcaoCode code = new IcaoCode("LPPR");
        assertNotEquals(code, "LPPR");
    }
}
