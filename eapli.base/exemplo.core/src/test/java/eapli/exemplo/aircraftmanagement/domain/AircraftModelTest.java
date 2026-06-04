package eapli.exemplo.aircraftmanagement.domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

public class AircraftModelTest {

    private Set<String> validEngines;

    @BeforeEach
    void setUp() {
        validEngines = new HashSet<>();
        validEngines.add("Turbofan-X");
        validEngines.add("GE90");
    }

    @Test
    void ensureValidAircraftModelIsCreated() {
        AircraftModel model = new AircraftModel("737 MAX", "Boeing", AircraftType.PASSENGER, "Turbofan",
                41000.0, 82000.0, 25000.0, 12000.0, 850.0, 127.0, 0.02, 0.5, validEngines, 189);
        assertNotNull(model);
    }

    @Test
    void ensureModelNameCannotBeNullOrEmpty() {
        assertThrows(IllegalArgumentException.class, () ->
                new AircraftModel(null, "Boeing", AircraftType.PASSENGER, "Turbofan",
                        41000.0, 82000.0, 25000.0, 12000.0, 850.0, 127.0, 0.02, 0.5, validEngines, 189));

        assertThrows(IllegalArgumentException.class, () ->
                new AircraftModel("   ", "Boeing", AircraftType.PASSENGER, "Turbofan",
                        41000.0, 82000.0, 25000.0, 12000.0, 850.0, 127.0, 0.02, 0.5, validEngines, 189));
    }

    @Test
    void ensureManufacturerCannotBeNullOrEmpty() {
        assertThrows(IllegalArgumentException.class, () ->
                new AircraftModel("737 MAX", null, AircraftType.PASSENGER, "Turbofan",
                        41000.0, 82000.0, 25000.0, 12000.0, 850.0, 127.0, 0.02, 0.5, validEngines, 189));

        assertThrows(IllegalArgumentException.class, () ->
                new AircraftModel("737 MAX", "  ", AircraftType.PASSENGER, "Turbofan",
                        41000.0, 82000.0, 25000.0, 12000.0, 850.0, 127.0, 0.02, 0.5, validEngines, 189));
    }

    @Test
    void ensureEnginesCannotBeNullOrEmpty() {
        assertThrows(IllegalArgumentException.class, () ->
                new AircraftModel("737 MAX", "Boeing", AircraftType.PASSENGER, "Turbofan",
                        41000.0, 82000.0, 25000.0, 12000.0, 850.0, 127.0, 0.02, 0.5, null, 189));

        assertThrows(IllegalArgumentException.class, () ->
                new AircraftModel("737 MAX", "Boeing", AircraftType.PASSENGER, "Turbofan",
                        41000.0, 82000.0, 25000.0, 12000.0, 850.0, 127.0, 0.02, 0.5, new HashSet<>(), 189));
    }

    @Test
    void ensureCanCertifyAdditionalEngine() {
        final AircraftModel model = new AircraftModel("737 MAX", "Boeing", AircraftType.PASSENGER, "Turbofan",
                41000.0, 82000.0, 25000.0, 12000.0, 850.0, 127.0, 0.02, 0.5, validEngines, 189);

        model.certifyEngine("CFM LEAP-1B");

        assertTrue(model.isEngineCertified("CFM LEAP-1B"));
        assertEquals(3, model.certifiedEngines().size());
    }

    @Test
    void ensureCannotCertifyDuplicateEngine() {
        final AircraftModel model = new AircraftModel("737 MAX", "Boeing", AircraftType.PASSENGER, "Turbofan",
                41000.0, 82000.0, 25000.0, 12000.0, 850.0, 127.0, 0.02, 0.5, validEngines, 189);

        assertThrows(IllegalArgumentException.class, () -> model.certifyEngine("GE90"));
    }

    @Test
    void ensureCannotCertifyNullOrEmptyEngineName() {
        final AircraftModel model = new AircraftModel("737 MAX", "Boeing", AircraftType.PASSENGER, "Turbofan",
                41000.0, 82000.0, 25000.0, 12000.0, 850.0, 127.0, 0.02, 0.5, validEngines, 189);

        assertThrows(IllegalArgumentException.class, () -> model.certifyEngine(null));
        assertThrows(IllegalArgumentException.class, () -> model.certifyEngine("   "));
    }

    @Test
    void ensurePassengerModelRequiresPositiveCapacity() {
        assertThrows(IllegalArgumentException.class, () ->
                new AircraftModel("737 MAX", "Boeing", AircraftType.PASSENGER, "Turbofan",
                        41000.0, 82000.0, 25000.0, 12000.0, 850.0, 127.0, 0.02, 0.5, validEngines, 0));
    }

    @Test
    void ensureEngineIsCertifiedChecksCorrectly() {
        AircraftModel model = new AircraftModel("737 MAX", "Boeing", AircraftType.PASSENGER, "Turbofan",
                41000.0, 82000.0, 25000.0, 12000.0, 850.0, 127.0, 0.02, 0.5, validEngines, 189);

        assertTrue(model.isEngineCertified("GE90"), "O motor GE90 está na lista de certificados, deve dar true.");
        assertFalse(model.isEngineCertified("Rolls-Royce"), "O motor Rolls-Royce não está na lista, deve dar false.");
    }

    @Test
    void ensureSameAsComparesNameAndManufacturer() {
        AircraftModel m1 = new AircraftModel("737 MAX", "Boeing", AircraftType.PASSENGER, "Turbofan", 41000.0, 82000.0, 25000.0, 12000.0, 850.0, 127.0, 0.02, 0.5, validEngines, 189);
        // m2 tem o mesmo nome e fabricante, mas pesos diferentes
        AircraftModel m2 = new AircraftModel("737 MAX", "Boeing", AircraftType.CARGO, "Turbofan", 10.0, 20.0, 30.0, 40.0, 50.0, 60.0, 0.1, 0.2, validEngines, 0);
        // m3 tem nome diferente
        AircraftModel m3 = new AircraftModel("A320", "Boeing", AircraftType.PASSENGER, "Turbofan", 41000.0, 82000.0, 25000.0, 12000.0, 850.0, 127.0, 0.02, 0.5, validEngines, 189);
        // m4 tem fabricante diferente
        AircraftModel m4 = new AircraftModel("737 MAX", "Airbus", AircraftType.PASSENGER, "Turbofan", 41000.0, 82000.0, 25000.0, 12000.0, 850.0, 127.0, 0.02, 0.5, validEngines, 189);

        assertTrue(m1.sameAs(m1));
        assertTrue(m1.sameAs(m2), "Mesmo nome e fabricante = mesma identidade de negócio.");
        assertFalse(m1.sameAs(m3));
        assertFalse(m1.sameAs(m4));
        assertFalse(m1.sameAs(null));
        assertFalse(m1.sameAs(new Object()));
    }
}