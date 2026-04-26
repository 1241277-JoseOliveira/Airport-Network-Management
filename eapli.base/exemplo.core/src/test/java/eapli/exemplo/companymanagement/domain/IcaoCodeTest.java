package eapli.exemplo.companymanagement.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link IcaoCode} value object.
 * Covers creation, validation, equality, compareTo, valueOf, and toString.
 */
class IcaoCodeTest {

    // ──────────────────────────────────────────────
    // Successful creation
    // ──────────────────────────────────────────────

    @Test
    void ensureValidThreeLetterCodeIsAccepted() {
        final IcaoCode code = new IcaoCode("TAP");
        assertEquals("TAP", code.toString());
    }

    @Test
    void ensureAlphanumericCodeIsAccepted() {
        final IcaoCode code = new IcaoCode("A2B");
        assertEquals("A2B", code.toString());
    }

    @Test
    void ensureLowercaseIsNormalizedToUppercase() {
        final IcaoCode code = new IcaoCode("tap");
        assertEquals("TAP", code.toString());
    }

    @Test
    void ensureMixedCaseIsNormalizedToUppercase() {
        final IcaoCode code = new IcaoCode("tAp");
        assertEquals("TAP", code.toString());
    }

    // ──────────────────────────────────────────────
    // Rejection – null / empty
    // ──────────────────────────────────────────────

    @Test
    void ensureNullCodeIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new IcaoCode(null));
    }

    @Test
    void ensureEmptyCodeIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new IcaoCode(""));
    }

    // ──────────────────────────────────────────────
    // Rejection – wrong length
    // ──────────────────────────────────────────────

    @Test
    void ensureTwoCharacterCodeIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new IcaoCode("TP"));
    }

    @Test
    void ensureSingleCharacterCodeIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new IcaoCode("T"));
    }

    @Test
    void ensureFourCharacterCodeIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new IcaoCode("TAPA"));
    }

    @Test
    void ensureFiveCharacterCodeIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new IcaoCode("TAPAP"));
    }

    // ──────────────────────────────────────────────
    // Rejection – special characters
    // ──────────────────────────────────────────────

    @Test
    void ensureSpecialCharacterCodeIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new IcaoCode("T@P"));
    }

    @Test
    void ensureSpaceInCodeIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new IcaoCode("T P"));
    }

    // ──────────────────────────────────────────────
    // equals / hashCode
    // ──────────────────────────────────────────────

    @Test
    void ensureSameCodesAreEqual() {
        final IcaoCode a = new IcaoCode("TAP");
        final IcaoCode b = new IcaoCode("TAP");
        assertEquals(a, b);
    }

    @Test
    void ensureDifferentCodesAreNotEqual() {
        final IcaoCode a = new IcaoCode("TAP");
        final IcaoCode b = new IcaoCode("BAW");
        assertNotEquals(a, b);
    }

    @Test
    void ensureEqualCodesHaveSameHashCode() {
        final IcaoCode a = new IcaoCode("TAP");
        final IcaoCode b = new IcaoCode("tap");
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    void ensureNotEqualToNull() {
        final IcaoCode code = new IcaoCode("TAP");
        assertNotEquals(null, code);
    }

    @Test
    void ensureNotEqualToDifferentType() {
        final IcaoCode code = new IcaoCode("TAP");
        assertNotEquals("TAP", code);
    }

    @Test
    void ensureEqualToSelf() {
        final IcaoCode code = new IcaoCode("TAP");
        assertEquals(code, code);
    }

    // ──────────────────────────────────────────────
    // compareTo
    // ──────────────────────────────────────────────

    @Test
    void ensureCompareToReturnsZeroForEqualCodes() {
        final IcaoCode a = new IcaoCode("TAP");
        final IcaoCode b = new IcaoCode("TAP");
        assertEquals(0, a.compareTo(b));
    }

    @Test
    void ensureCompareToReturnsNegativeForLesserCode() {
        final IcaoCode a = new IcaoCode("BAW");
        final IcaoCode b = new IcaoCode("TAP");
        assertTrue(a.compareTo(b) < 0);
    }

    @Test
    void ensureCompareToReturnsPositiveForGreaterCode() {
        final IcaoCode a = new IcaoCode("TAP");
        final IcaoCode b = new IcaoCode("BAW");
        assertTrue(a.compareTo(b) > 0);
    }

    // ──────────────────────────────────────────────
    // valueOf factory
    // ──────────────────────────────────────────────

    @Test
    void ensureValueOfCreatesEquivalentInstance() {
        final IcaoCode a = new IcaoCode("TAP");
        final IcaoCode b = IcaoCode.valueOf("TAP");
        assertEquals(a, b);
    }

    // ──────────────────────────────────────────────
    // toString
    // ──────────────────────────────────────────────

    @Test
    void ensureToStringReturnsUppercaseCode() {
        assertEquals("DLH", new IcaoCode("dlh").toString());
    }
}
