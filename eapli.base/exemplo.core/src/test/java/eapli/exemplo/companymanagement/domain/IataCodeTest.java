package eapli.exemplo.companymanagement.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link IataCode} value object.
 * Covers creation, validation, equality, compareTo, valueOf, and toString.
 */
class IataCodeTest {

    // ──────────────────────────────────────────────
    // Successful creation
    // ──────────────────────────────────────────────

    @Test
    void ensureValidTwoLetterCodeIsAccepted() {
        final IataCode code = new IataCode("TP");
        assertEquals("TP", code.toString());
    }

    @Test
    void ensureValidTwoDigitCodeIsAccepted() {
        final IataCode code = new IataCode("2N");
        assertEquals("2N", code.toString());
    }

    @Test
    void ensureLowercaseIsNormalizedToUppercase() {
        final IataCode code = new IataCode("tp");
        assertEquals("TP", code.toString());
    }

    @Test
    void ensureMixedCaseIsNormalizedToUppercase() {
        final IataCode code = new IataCode("tP");
        assertEquals("TP", code.toString());
    }

    // ──────────────────────────────────────────────
    // Rejection – null / empty
    // ──────────────────────────────────────────────

    @Test
    void ensureNullCodeIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new IataCode(null));
    }

    @Test
    void ensureEmptyCodeIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new IataCode(""));
    }

    // ──────────────────────────────────────────────
    // Rejection – wrong length
    // ──────────────────────────────────────────────

    @Test
    void ensureSingleCharacterCodeIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new IataCode("T"));
    }

    @Test
    void ensureThreeCharacterCodeIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new IataCode("TAP"));
    }

    @Test
    void ensureFourCharacterCodeIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new IataCode("TAPA"));
    }

    // ──────────────────────────────────────────────
    // Rejection – special characters
    // ──────────────────────────────────────────────

    @Test
    void ensureSpecialCharacterCodeIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new IataCode("T@"));
    }

    @Test
    void ensureSpaceInCodeIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new IataCode("T "));
    }

    // ──────────────────────────────────────────────
    // equals / hashCode
    // ──────────────────────────────────────────────

    @Test
    void ensureSameCodesAreEqual() {
        final IataCode a = new IataCode("TP");
        final IataCode b = new IataCode("TP");
        assertEquals(a, b);
    }

    @Test
    void ensureDifferentCodesAreNotEqual() {
        final IataCode a = new IataCode("TP");
        final IataCode b = new IataCode("BA");
        assertNotEquals(a, b);
    }

    @Test
    void ensureEqualCodesHaveSameHashCode() {
        final IataCode a = new IataCode("TP");
        final IataCode b = new IataCode("tp");
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    void ensureNotEqualToNull() {
        final IataCode code = new IataCode("TP");
        assertNotEquals(null, code);
    }

    @Test
    void ensureNotEqualToDifferentType() {
        final IataCode code = new IataCode("TP");
        assertNotEquals("TP", code);
    }

    @Test
    void ensureEqualToSelf() {
        final IataCode code = new IataCode("TP");
        assertEquals(code, code);
    }

    // ──────────────────────────────────────────────
    // compareTo
    // ──────────────────────────────────────────────

    @Test
    void ensureCompareToReturnsZeroForEqualCodes() {
        final IataCode a = new IataCode("TP");
        final IataCode b = new IataCode("TP");
        assertEquals(0, a.compareTo(b));
    }

    @Test
    void ensureCompareToReturnsNegativeForLesserCode() {
        final IataCode a = new IataCode("BA");
        final IataCode b = new IataCode("TP");
        assertTrue(a.compareTo(b) < 0);
    }

    @Test
    void ensureCompareToReturnsPositiveForGreaterCode() {
        final IataCode a = new IataCode("TP");
        final IataCode b = new IataCode("BA");
        assertTrue(a.compareTo(b) > 0);
    }

    // ──────────────────────────────────────────────
    // valueOf factory
    // ──────────────────────────────────────────────

    @Test
    void ensureValueOfCreatesEquivalentInstance() {
        final IataCode a = new IataCode("TP");
        final IataCode b = IataCode.valueOf("TP");
        assertEquals(a, b);
    }

    // ──────────────────────────────────────────────
    // toString
    // ──────────────────────────────────────────────

    @Test
    void ensureToStringReturnsUppercaseCode() {
        assertEquals("LH", new IataCode("lh").toString());
    }
}
