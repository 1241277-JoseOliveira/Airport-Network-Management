package eapli.exemplo.aircraftmanagement.domain;

import eapli.exemplo.airportmanagement.domain.CountryCode;
import eapli.exemplo.companymanagement.domain.AirTransportCompany;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

public class AircraftTest {

    private AircraftModel mockModel;
    private AirTransportCompany mockCompany;
    private AircraftRegistration validReg;
    private CountryCode validCountry;
    private EngineModelName validEngine;
    private EngineModelName badEngine;

    @BeforeEach
    void setUp() {
        mockModel = Mockito.mock(AircraftModel.class);
        mockCompany = Mockito.mock(AirTransportCompany.class);
        validReg = new AircraftRegistration("CS-TQM");
        validCountry = new CountryCode("PT");
        validEngine = new EngineModelName("Turbofan");
        badEngine = new EngineModelName("BadEngine");

        when(mockModel.isEngineCertified(validEngine)).thenReturn(true);
        when(mockModel.isEngineCertified(badEngine)).thenReturn(false);
        when(mockModel.carriesPassengers()).thenReturn(true);
        when(mockModel.maxPassengerCapacity()).thenReturn(new MaxPassengerCapacity(189));
    }

    @Test
    void ensureRegistrationCannotBeNull() {
        assertThrows(IllegalArgumentException.class, () ->
                new Aircraft(null, mockModel, mockCompany, validEngine, 10, 20, 100, validCountry, OperationalStatus.ACTIVE));
    }

    @Test
    void ensureModelCannotBeNull() {
        assertThrows(IllegalArgumentException.class, () ->
                new Aircraft(validReg, null, mockCompany, validEngine, 10, 20, 100, validCountry, OperationalStatus.ACTIVE));
    }

    @Test
    void ensureCompanyCannotBeNull() {
        assertThrows(IllegalArgumentException.class, () ->
                new Aircraft(validReg, mockModel, null, validEngine, 10, 20, 100, validCountry, OperationalStatus.ACTIVE));
    }

    @Test
    void ensureCountryCannotBeNull() {
        assertThrows(IllegalArgumentException.class, () ->
                new Aircraft(validReg, mockModel, mockCompany, validEngine, 10, 20, 100, null, OperationalStatus.ACTIVE));
    }

    @Test
    void ensureStatusCannotBeNull() {
        assertThrows(IllegalArgumentException.class, () ->
                new Aircraft(validReg, mockModel, mockCompany, validEngine, 10, 20, 100, validCountry, null));
    }

    @Test
    void ensureCannotUseUncertifiedEngine() {
        assertThrows(IllegalArgumentException.class, () ->
                new Aircraft(validReg, mockModel, mockCompany, badEngine, 10, 20, 100, validCountry, OperationalStatus.ACTIVE));
    }

    @Test
    void ensureCannotExceedModelPassengerCapacity() {
        assertThrows(IllegalArgumentException.class, () ->
                new Aircraft(validReg, mockModel, mockCompany, validEngine, 50, 50, 100, validCountry, OperationalStatus.ACTIVE));
    }

    @Test
    void ensureValidAircraftIsCreatedSuccessfully() {
        Aircraft aircraft = new Aircraft(validReg, mockModel, mockCompany, validEngine, 10, 20, 100, validCountry, OperationalStatus.ACTIVE);
        assertNotNull(aircraft);
    }

    @Test
    void ensureSameAsComparesIdentitiesCorrectly() {
        Aircraft a1 = new Aircraft(validReg, mockModel, mockCompany, validEngine, 10, 20, 100, validCountry, OperationalStatus.ACTIVE);
        Aircraft a2 = new Aircraft(validReg, mockModel, mockCompany, validEngine, 10, 20, 100, validCountry, OperationalStatus.ACTIVE);
        Aircraft a3 = new Aircraft(new AircraftRegistration("N-123"), mockModel, mockCompany, validEngine, 10, 20, 100, validCountry, OperationalStatus.ACTIVE);

        assertTrue(a1.sameAs(a1));
        assertTrue(a1.sameAs(a2));
        assertFalse(a1.sameAs(a3));
        assertFalse(a1.sameAs(null));
        assertFalse(a1.sameAs(new Object()));
    }
}