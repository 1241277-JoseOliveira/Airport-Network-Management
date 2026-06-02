package eapli.exemplo.aircraftmanagement.domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

public class AircraftModelTest {

    private Set<EngineModelName> validEngines;

    @BeforeEach
    void setUp() {
        validEngines = new HashSet<>();
        validEngines.add(new EngineModelName("Turbofan-X"));
        validEngines.add(new EngineModelName("GE90"));
    }

    @Test
    void ensureValidAircraftModelIsCreated() {
        AircraftModel model = new AircraftModel(
                new AircraftModelName("737 MAX"),
                new Manufacturer("Boeing"),
                AircraftType.PASSENGER,
                EngineType.TURBOFAN,
                new EmptyWeight(41000.0),
                new MaxTakeOffWeight(82000.0),
                new MaxFuelCapacity(25000.0),
                new ServiceCeiling(12000.0),
                new CruiseSpeed(850.0),
                new WingArea(127.0),
                new DragCoefficient(0.02),
                new LiftCoefficient(0.5),
                validEngines,
                new MaxPassengerCapacity(189)
        );
        assertNotNull(model);
    }

    @Test
    void ensureModelNameCannotBeNullOrEmpty() {
        assertThrows(IllegalArgumentException.class, () ->
                new AircraftModelName(null));

        assertThrows(IllegalArgumentException.class, () ->
                new AircraftModelName("   "));
    }

    @Test
    void ensureManufacturerCannotBeNullOrEmpty() {
        assertThrows(IllegalArgumentException.class, () ->
                new Manufacturer(null));

        assertThrows(IllegalArgumentException.class, () ->
                new Manufacturer("  "));
    }

    @Test
    void ensureEnginesCannotBeNullOrEmpty() {
        assertThrows(IllegalArgumentException.class, () ->
                new AircraftModel(
                        new AircraftModelName("737 MAX"),
                        new Manufacturer("Boeing"),
                        AircraftType.PASSENGER,
                        EngineType.TURBOFAN,
                        new EmptyWeight(41000.0),
                        new MaxTakeOffWeight(82000.0),
                        new MaxFuelCapacity(25000.0),
                        new ServiceCeiling(12000.0),
                        new CruiseSpeed(850.0),
                        new WingArea(127.0),
                        new DragCoefficient(0.02),
                        new LiftCoefficient(0.5),
                        null,
                        new MaxPassengerCapacity(189)
                ));

        assertThrows(IllegalArgumentException.class, () ->
                new AircraftModel(
                        new AircraftModelName("737 MAX"),
                        new Manufacturer("Boeing"),
                        AircraftType.PASSENGER,
                        EngineType.TURBOFAN,
                        new EmptyWeight(41000.0),
                        new MaxTakeOffWeight(82000.0),
                        new MaxFuelCapacity(25000.0),
                        new ServiceCeiling(12000.0),
                        new CruiseSpeed(850.0),
                        new WingArea(127.0),
                        new DragCoefficient(0.02),
                        new LiftCoefficient(0.5),
                        new HashSet<>(),
                        new MaxPassengerCapacity(189)
                ));
    }

    @Test
    void ensureCanCertifyAdditionalEngine() {
        final AircraftModel model = new AircraftModel(
                new AircraftModelName("737 MAX"),
                new Manufacturer("Boeing"),
                AircraftType.PASSENGER,
                EngineType.TURBOFAN,
                new EmptyWeight(41000.0),
                new MaxTakeOffWeight(82000.0),
                new MaxFuelCapacity(25000.0),
                new ServiceCeiling(12000.0),
                new CruiseSpeed(850.0),
                new WingArea(127.0),
                new DragCoefficient(0.02),
                new LiftCoefficient(0.5),
                validEngines,
                new MaxPassengerCapacity(189)
        );

        model.certifyEngine(new EngineModelName("CFM LEAP-1B"));

        assertTrue(model.isEngineCertified(new EngineModelName("CFM LEAP-1B")));
        assertEquals(3, model.certifiedEngines().size());
    }

    @Test
    void ensureCannotCertifyDuplicateEngine() {
        final AircraftModel model = new AircraftModel(
                new AircraftModelName("737 MAX"),
                new Manufacturer("Boeing"),
                AircraftType.PASSENGER,
                EngineType.TURBOFAN,
                new EmptyWeight(41000.0),
                new MaxTakeOffWeight(82000.0),
                new MaxFuelCapacity(25000.0),
                new ServiceCeiling(12000.0),
                new CruiseSpeed(850.0),
                new WingArea(127.0),
                new DragCoefficient(0.02),
                new LiftCoefficient(0.5),
                validEngines,
                new MaxPassengerCapacity(189)
        );

        assertThrows(IllegalArgumentException.class, () -> model.certifyEngine(new EngineModelName("GE90")));
    }

    @Test
    void ensureCannotCertifyNullEngineName() {
        final AircraftModel model = new AircraftModel(
                new AircraftModelName("737 MAX"),
                new Manufacturer("Boeing"),
                AircraftType.PASSENGER,
                EngineType.TURBOFAN,
                new EmptyWeight(41000.0),
                new MaxTakeOffWeight(82000.0),
                new MaxFuelCapacity(25000.0),
                new ServiceCeiling(12000.0),
                new CruiseSpeed(850.0),
                new WingArea(127.0),
                new DragCoefficient(0.02),
                new LiftCoefficient(0.5),
                validEngines,
                new MaxPassengerCapacity(189)
        );

        assertThrows(IllegalArgumentException.class, () -> model.certifyEngine((EngineModelName) null));
    }

    @Test
    void ensurePassengerModelRequiresPositiveCapacity() {
        assertThrows(IllegalArgumentException.class, () ->
                new AircraftModel(
                        new AircraftModelName("737 MAX"),
                        new Manufacturer("Boeing"),
                        AircraftType.PASSENGER,
                        EngineType.TURBOFAN,
                        new EmptyWeight(41000.0),
                        new MaxTakeOffWeight(82000.0),
                        new MaxFuelCapacity(25000.0),
                        new ServiceCeiling(12000.0),
                        new CruiseSpeed(850.0),
                        new WingArea(127.0),
                        new DragCoefficient(0.02),
                        new LiftCoefficient(0.5),
                        validEngines,
                        new MaxPassengerCapacity(0)
                ));
    }

    @Test
    void ensureEngineIsCertifiedChecksCorrectly() {
        AircraftModel model = new AircraftModel(
                new AircraftModelName("737 MAX"),
                new Manufacturer("Boeing"),
                AircraftType.PASSENGER,
                EngineType.TURBOFAN,
                new EmptyWeight(41000.0),
                new MaxTakeOffWeight(82000.0),
                new MaxFuelCapacity(25000.0),
                new ServiceCeiling(12000.0),
                new CruiseSpeed(850.0),
                new WingArea(127.0),
                new DragCoefficient(0.02),
                new LiftCoefficient(0.5),
                validEngines,
                new MaxPassengerCapacity(189)
        );

        assertTrue(model.isEngineCertified(new EngineModelName("GE90")), "O motor GE90 está na lista de certificados, deve dar true.");
        assertFalse(model.isEngineCertified(new EngineModelName("Rolls-Royce")), "O motor Rolls-Royce não está na lista, deve dar false.");
    }

    @Test
    void ensureSameAsComparesNameAndManufacturer() {
        AircraftModel m1 = new AircraftModel(
                new AircraftModelName("737 MAX"),
                new Manufacturer("Boeing"),
                AircraftType.PASSENGER,
                EngineType.TURBOFAN,
                new EmptyWeight(41000.0),
                new MaxTakeOffWeight(82000.0),
                new MaxFuelCapacity(25000.0),
                new ServiceCeiling(12000.0),
                new CruiseSpeed(850.0),
                new WingArea(127.0),
                new DragCoefficient(0.02),
                new LiftCoefficient(0.5),
                validEngines,
                new MaxPassengerCapacity(189)
        );
        AircraftModel m2 = new AircraftModel(
                new AircraftModelName("737 MAX"),
                new Manufacturer("Boeing"),
                AircraftType.CARGO,
                EngineType.TURBOFAN,
                new EmptyWeight(10.0),
                new MaxTakeOffWeight(20.0),
                new MaxFuelCapacity(30.0),
                new ServiceCeiling(40.0),
                new CruiseSpeed(50.0),
                new WingArea(60.0),
                new DragCoefficient(0.1),
                new LiftCoefficient(0.2),
                validEngines,
                new MaxPassengerCapacity(0)
        );
        AircraftModel m3 = new AircraftModel(
                new AircraftModelName("A320"),
                new Manufacturer("Boeing"),
                AircraftType.PASSENGER,
                EngineType.TURBOFAN,
                new EmptyWeight(41000.0),
                new MaxTakeOffWeight(82000.0),
                new MaxFuelCapacity(25000.0),
                new ServiceCeiling(12000.0),
                new CruiseSpeed(850.0),
                new WingArea(127.0),
                new DragCoefficient(0.02),
                new LiftCoefficient(0.5),
                validEngines,
                new MaxPassengerCapacity(189)
        );
        AircraftModel m4 = new AircraftModel(
                new AircraftModelName("737 MAX"),
                new Manufacturer("Airbus"),
                AircraftType.PASSENGER,
                EngineType.TURBOFAN,
                new EmptyWeight(41000.0),
                new MaxTakeOffWeight(82000.0),
                new MaxFuelCapacity(25000.0),
                new ServiceCeiling(12000.0),
                new CruiseSpeed(850.0),
                new WingArea(127.0),
                new DragCoefficient(0.02),
                new LiftCoefficient(0.5),
                validEngines,
                new MaxPassengerCapacity(189)
        );

        assertTrue(m1.sameAs(m1));
        assertTrue(m1.sameAs(m2), "Mesmo nome e fabricante = mesma identidade de negócio.");
        assertFalse(m1.sameAs(m3));
        assertFalse(m1.sameAs(m4));
        assertFalse(m1.sameAs(null));
        assertFalse(m1.sameAs(new Object()));
    }
}