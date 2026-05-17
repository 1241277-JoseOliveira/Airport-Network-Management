package eapli.exemplo.aircraftmanagement.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EngineFuelTypeTest {

    @Test
    void ensureAllFuelTypesAreDefined() {
        assertNotNull(EngineFuelType.JET_A1);
        assertNotNull(EngineFuelType.AVGAS);
        assertNotNull(EngineFuelType.ELECTRICITY);
        assertNotNull(EngineFuelType.BIODIESEL);
    }

    @Test
    void ensureFuelTypeCountIsCorrect() {
        assertEquals(4, EngineFuelType.values().length);
    }

    @Test
    void ensureJetA1IsAvailable() {
        assertTrue(contains(EngineFuelType.JET_A1));
    }

    @Test
    void ensureElectricityIsAvailable() {
        assertTrue(contains(EngineFuelType.ELECTRICITY));
        // AC4: System should support new fuel types in the future
        // ELECTRICITY demonstrates future-proofing for alternative propulsion
    }

    @Test
    void ensureBiodieselIsAvailable() {
        assertTrue(contains(EngineFuelType.BIODIESEL));
        // AC5: Pre-loading fuel types is acceptable for MVP
    }

    private boolean contains(EngineFuelType target) {
        for (EngineFuelType f : EngineFuelType.values()) {
            if (f == target) return true;
        }
        return false;
    }
}
