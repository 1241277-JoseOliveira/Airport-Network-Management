package eapli.exemplo.aircraftmanagement.domain;

import eapli.exemplo.airportmanagement.domain.CountryCode;
import eapli.exemplo.companymanagement.domain.AirTransportCompany;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

class AircraftRetireTest {

    private AircraftModel mockModel;
    private AirTransportCompany mockCompany;
    private Aircraft aircraft;

    @BeforeEach
    void setUp() {
        mockModel = Mockito.mock(AircraftModel.class);
        mockCompany = Mockito.mock(AirTransportCompany.class);
        when(mockModel.isEngineCertified(new EngineModelName("Turbofan"))).thenReturn(true);
        when(mockModel.carriesPassengers()).thenReturn(true);
        when(mockModel.maxPassengerCapacity()).thenReturn(new MaxPassengerCapacity(189));
        aircraft = new Aircraft(
                new AircraftRegistration("CS-TQM"),
                mockModel,
                mockCompany,
                new EngineModelName("Turbofan"),
                10,
                20,
                100,
                new CountryCode("PT"),
                OperationalStatus.ACTIVE);
    }

    @Test
    void ensureRetireChangesStatusToRetired() {
        aircraft.retire();
        assertEquals(OperationalStatus.RETIRED, aircraft.status());
        assertTrue(aircraft.isRetired());
    }

    @Test
    void ensureCannotRetireTwice() {
        aircraft.retire();
        assertThrows(IllegalStateException.class, aircraft::retire);
    }

    @Test
    void ensureCannotCreateFlightForRetiredAircraft() {
        aircraft.retire();
        assertThrows(IllegalStateException.class, aircraft::ensureOperationalForNewFlight);
    }
}
