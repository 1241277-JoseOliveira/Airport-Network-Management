package eapli.exemplo.aircraftmanagement.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ManufacturerTest {

    @Test
    void ensureValidManufacturerIsAccepted() {
        Manufacturer m = new Manufacturer("CFM International");
        assertEquals("CFM International", m.toString());
    }

    @Test
    void ensureNullManufacturerIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Manufacturer(null));
    }

    @Test
    void ensureEmptyManufacturerIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Manufacturer(""));
    }

    @Test
    void ensureBlankManufacturerIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Manufacturer("   "));
    }

    @Test
    void ensureSameManufacturersAreEqual() {
        Manufacturer a = new Manufacturer("CFM International");
        Manufacturer b = new Manufacturer("CFM International");
        assertEquals(a, b);
    }

    @Test
    void ensureDifferentManufacturersAreNotEqual() {
        Manufacturer a = new Manufacturer("CFM International");
        Manufacturer b = new Manufacturer("Rolls-Royce");
        assertNotEquals(a, b);
    }

    @Test
    void ensureCompareToWorks() {
        Manufacturer a = new Manufacturer("A");
        Manufacturer b = new Manufacturer("B");
        assertTrue(a.compareTo(b) < 0);
        assertTrue(b.compareTo(a) > 0);
        assertEquals(0, a.compareTo(new Manufacturer("A")));
    }
}
