package eapli.exemplo.aircraftmanagement.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EngineTypeTest {

    @Test
    void ensureAllEngineTypesAreDefined() {
        assertNotNull(EngineType.TURBOPROP);
        assertNotNull(EngineType.TURBOFAN);
        assertNotNull(EngineType.TURBOJET);
        assertNotNull(EngineType.RAM_JET);
        assertNotNull(EngineType.ELECTRIC_PROPELLER);
        assertNotNull(EngineType.PISTON);
    }

    @Test
    void ensureEngineTypeCountIsCorrect() {
        assertEquals(6, EngineType.values().length);
    }

    @Test
    void ensureTurboFanIsAvailable() {
        assertTrue(contains(EngineType.TURBOFAN));
    }

    @Test
    void ensureElectricPropellerIsAvailable() {
        assertTrue(contains(EngineType.ELECTRIC_PROPELLER));
        // AC4: System should support new motorization types in the future
        // ELECTRIC_PROPELLER demonstrates future-proofing
    }

    private boolean contains(EngineType target) {
        for (EngineType t : EngineType.values()) {
            if (t == target) return true;
        }
        return false;
    }
}
