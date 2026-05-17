package eapli.exemplo.aircraftmanagement.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EngineModelNameTest {

    @Test
    void ensureValidNameIsAccepted() {
        EngineModelName name = new EngineModelName("CFM LEAP-1B");
        assertEquals("CFM LEAP-1B", name.toString());
    }

    @Test
    void ensureNullNameIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new EngineModelName(null));
    }

    @Test
    void ensureEmptyNameIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new EngineModelName(""));
    }

    @Test
    void ensureBlankNameIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new EngineModelName("   "));
    }

    @Test
    void ensureSameNamesAreEqual() {
        EngineModelName a = new EngineModelName("CFM LEAP-1B");
        EngineModelName b = new EngineModelName("CFM LEAP-1B");
        assertEquals(a, b);
    }

    @Test
    void ensureDifferentNamesAreNotEqual() {
        EngineModelName a = new EngineModelName("CFM LEAP-1B");
        EngineModelName b = new EngineModelName("GE90");
        assertNotEquals(a, b);
    }

    @Test
    void ensureCompareToWorks() {
        EngineModelName a = new EngineModelName("A");
        EngineModelName b = new EngineModelName("B");
        assertTrue(a.compareTo(b) < 0);
        assertTrue(b.compareTo(a) > 0);
        assertEquals(0, a.compareTo(new EngineModelName("A")));
    }
}
