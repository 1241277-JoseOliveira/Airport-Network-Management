package eapli.exemplo.aircraftmanagement.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AircraftEngineModelTest {

    private final EngineModelName validName = new EngineModelName("CFM LEAP-1B");
    private final Manufacturer validManufacturer = new Manufacturer("CFM International");
    private final EngineType validEngineType = EngineType.TURBOFAN;
    private final Power validPower = new Power(130.0); // e.g. kN
    private final EngineFuelType validFuelType = EngineFuelType.JET_A1;
    private final Efficiency validEfficiency = new Efficiency(0.5); // SFC

    @Test
    void ensureCanCreateValidAircraftEngineModel() {
        // Arrange & Act
        AircraftEngineModel engineModel = new AircraftEngineModel(
                validName, validManufacturer, validEngineType, validPower, validFuelType, validEfficiency);

        // Assert
        assertNotNull(engineModel);
        assertEquals(validName, engineModel.modelName());
        assertEquals(validManufacturer, engineModel.manufacturer());
        assertEquals(validEngineType, engineModel.type());
        assertEquals(validPower, engineModel.power());
        assertEquals(validFuelType, engineModel.fuelType());
        assertEquals(validEfficiency, engineModel.efficiency());
    }

    @Test
    void ensureAircraftEngineModelCannotHaveNullParameters() {
        // Arrange, Act & Assert
        assertThrows(IllegalArgumentException.class, () ->
                new AircraftEngineModel(null, validManufacturer, validEngineType, validPower, validFuelType, validEfficiency));

        assertThrows(IllegalArgumentException.class, () ->
                new AircraftEngineModel(validName, null, validEngineType, validPower, validFuelType, validEfficiency));
        
        assertThrows(IllegalArgumentException.class, () ->
                new AircraftEngineModel(validName, validManufacturer, null, validPower, validFuelType, validEfficiency));

        assertThrows(IllegalArgumentException.class, () ->
                new AircraftEngineModel(validName, validManufacturer, validEngineType, null, validFuelType, validEfficiency));
    }

    @Test
    void ensureEngineModelNameCannotBeEmpty() {
        assertThrows(IllegalArgumentException.class, () -> new EngineModelName(""));
        assertThrows(IllegalArgumentException.class, () -> new EngineModelName("   "));
        assertThrows(IllegalArgumentException.class, () -> new EngineModelName(null));
    }

    @Test
    void ensureManufacturerCannotBeEmpty() {
        assertThrows(IllegalArgumentException.class, () -> new Manufacturer(""));
        assertThrows(IllegalArgumentException.class, () -> new Manufacturer("   "));
        assertThrows(IllegalArgumentException.class, () -> new Manufacturer(null));
    }

    @Test
    void ensurePowerMustBePositive() {
        assertThrows(IllegalArgumentException.class, () -> new Power(0));
        assertThrows(IllegalArgumentException.class, () -> new Power(-10.5));
    }

    @Test
    void ensureEfficiencyMustBePositive() {
        assertThrows(IllegalArgumentException.class, () -> new Efficiency(0));
        assertThrows(IllegalArgumentException.class, () -> new Efficiency(-0.5));
    }

    @Test
    void ensureSameAsComparesNameAndManufacturer() {
        // Arrange
        AircraftEngineModel engine1 = new AircraftEngineModel(
                validName, validManufacturer, validEngineType, validPower, validFuelType, validEfficiency);
        AircraftEngineModel engine2 = new AircraftEngineModel(
                validName, validManufacturer, EngineType.TURBOPROP, new Power(100), EngineFuelType.AVGAS, new Efficiency(0.8));
        
        AircraftEngineModel engine3 = new AircraftEngineModel(
                new EngineModelName("Different Model"), validManufacturer, validEngineType, validPower, validFuelType, validEfficiency);

        // Act & Assert
        assertTrue(engine1.sameAs(engine2)); // Name and Manufacturer match
        assertFalse(engine1.sameAs(engine3)); // Different name
    }
}
