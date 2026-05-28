package eapli.exemplo.pilotmanagement.domain;

import eapli.exemplo.companymanagement.domain.IataCode;
import org.junit.jupiter.api.Test;
import java.util.HashSet;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;

class PilotTest {

    @Test
    void ensureValidPilotCreated() {
        final Set<Long> models = new HashSet<>();
        models.add(1L);
        models.add(2L);

        final Pilot pilot = new Pilot("pilot1", IataCode.valueOf("TP"), models);
        assertNotNull(pilot);
        assertEquals("pilot1", pilot.systemUsername());
        assertEquals(IataCode.valueOf("TP"), pilot.companyIataCode());
        assertEquals(2, pilot.certifiedAircraftModels().size());
        assertTrue(pilot.isActive());
    }

    @Test
    void ensurePilotRequiresUsername() {
        final Set<Long> models = new HashSet<>();
        models.add(1L);

        assertThrows(IllegalArgumentException.class, () -> new Pilot(null, IataCode.valueOf("TP"), models));
        assertThrows(IllegalArgumentException.class, () -> new Pilot("   ", IataCode.valueOf("TP"), models));
    }

    @Test
    void ensurePilotRequiresCompany() {
        final Set<Long> models = new HashSet<>();
        models.add(1L);

        assertThrows(IllegalArgumentException.class, () -> new Pilot("pilot1", null, models));
    }

    @Test
    void ensurePilotRequiresCertifiedModels() {
        assertThrows(IllegalArgumentException.class, () -> new Pilot("pilot1", IataCode.valueOf("TP"), null));
        assertThrows(IllegalArgumentException.class, () -> new Pilot("pilot1", IataCode.valueOf("TP"), new HashSet<>()));
    }

    @Test
    void ensureDeactivateAndActivateWork() {
        final Set<Long> models = new HashSet<>();
        models.add(1L);

        final Pilot pilot = new Pilot("pilot1", IataCode.valueOf("TP"), models);
        assertTrue(pilot.isActive());
        pilot.deactivate();
        assertFalse(pilot.isActive());
        pilot.activate();
        assertTrue(pilot.isActive());
    }
}
