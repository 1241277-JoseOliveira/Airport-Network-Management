package eapli.exemplo.aircraftmanagement.domain;

import eapli.exemplo.airportmanagement.domain.CountryCode;
import eapli.exemplo.companymanagement.domain.AirTransportCompany;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

import java.util.HashSet;
import java.util.Set;

public class AircraftTest {

    private AircraftModel mockModel;
    private AirTransportCompany mockCompany;
    private AircraftRegistration validReg;
    private CountryCode validCountry;

    @BeforeEach
    void setUp() {
        mockModel = mock(AircraftModel.class);
        mockCompany = mock(AirTransportCompany.class);
        validReg = new AircraftRegistration("CS-TQM");
        validCountry = new CountryCode("PT");

        // Simular que o modelo aceita o motor "Trent-700"
        when(mockModel.isEngineCertified("Trent-700")).thenReturn(true);
        // Simular que o modelo tem capacidade para 200 lugares
        // Nota: se ainda não tens este método no modelo, o teste falhará até o criares
        // when(mockModel.maxCapacity()).thenReturn(200);
    }

    @Test
    void ensureAircraftIsCreatedWithValidData() {
        Aircraft aircraft = new Aircraft(validReg, mockModel, mockCompany, "Trent-700",
                10, 20, 100, validCountry, OperationalStatus.ACTIVE);
        assertNotNull(aircraft);
    }

    @Test
    void ensureCannotCreateAircraftWithUncertifiedEngine() {
        // Motor "Merlin" não está no mockModel
        assertThrows(IllegalArgumentException.class, () ->
                new Aircraft(validReg, mockModel, mockCompany, "Merlin", 10, 20, 100, validCountry, OperationalStatus.ACTIVE)
        );
    }

    @Test
    void ensureAircraftRegistrationCannotBeNull() {
        assertThrows(IllegalArgumentException.class, () ->
                new Aircraft(null, mockModel, mockCompany, "Trent-700", 10, 20, 100, validCountry, OperationalStatus.ACTIVE)
        );
    }
}