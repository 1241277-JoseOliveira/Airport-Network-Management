package eapli.exemplo.aircraftmanagement.domain;

import org.junit.jupiter.api.Test;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

public class AircraftModelTest {

    private final String validName = "737 MAX 8";
    private final String validManufacturer = "Boeing";
    private final AircraftType validType = AircraftType.PASSENGER;
    private final String validEngine = "CFM LEAP-1B";

    private Set<String> getValidEngines() {
        Set<String> engines = new HashSet<>();
        engines.add(validEngine);
        return engines;
    }

    // Método auxiliar para criar o avião. Ajusta os números caso o teu construtor peça outra ordem!
    private AircraftModel buildModel(String name, String manufacturer, Set<String> engines) {
        return new AircraftModel(
                name, manufacturer, validType, "2x Turbofan",
                41000.0, 82000.0, 20000.0, 12000.0,
                850.0, 127.0, 0.02, 0.5, engines
        );
    }

    @Test
    public void ensureAircraftModelMustHaveName() {
        assertThrows(IllegalArgumentException.class, () ->
                buildModel(null, validManufacturer, getValidEngines()));

        assertThrows(IllegalArgumentException.class, () ->
                buildModel("   ", validManufacturer, getValidEngines()));
    }

    @Test
    public void ensureAircraftModelMustHaveManufacturer() {
        assertThrows(IllegalArgumentException.class, () ->
                buildModel(validName, null, getValidEngines()));
    }

    @Test
    public void ensureAircraftModelMustHaveAtLeastOneEngine() {
        // Regra da US055: Tem de ter pelo menos 1 motor!
        Set<String> emptyEngines = new HashSet<>();
        assertThrows(IllegalArgumentException.class, () ->
                buildModel(validName, validManufacturer, emptyEngines));

        assertThrows(IllegalArgumentException.class, () ->
                buildModel(validName, validManufacturer, null));
    }

    @Test
    public void ensureAircraftModelIsCreatedSuccessfully() {
        AircraftModel model = buildModel(validName, validManufacturer, getValidEngines());
        assertNotNull(model);
    }

    @Test
    public void ensureSameAsComparesNameAndManufacturer() {
        AircraftModel model1 = buildModel(validName, validManufacturer, getValidEngines());
        AircraftModel model2 = buildModel(validName, validManufacturer, getValidEngines());
        AircraftModel model3 = buildModel("A320", "Airbus", getValidEngines());

        assertTrue(model1.sameAs(model2));
        assertFalse(model1.sameAs(model3));
    }
}