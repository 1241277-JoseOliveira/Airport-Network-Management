package eapli.exemplo.aircraftmanagement.application;

import eapli.exemplo.aircraftmanagement.domain.*;
import eapli.exemplo.aircraftmanagement.repositories.AircraftRepository;
import eapli.exemplo.airportmanagement.domain.CountryCode;
import eapli.exemplo.companymanagement.domain.AirTransportCompany;
import eapli.exemplo.flightmanagement.repositories.FlightRepository;
import eapli.exemplo.flightplanmanagement.repositories.FlightPlanRepository;
import eapli.exemplo.usermanagement.domain.AlSafeRoles;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class RetireAircraftControllerTest {

    @Mock private AuthorizationService authz;
    @Mock private AircraftRepository aircraftRepository;
    @Mock private FlightRepository flightRepository;
    @Mock private FlightPlanRepository flightPlanRepository;
    @Mock private AircraftModel model;
    @Mock private AirTransportCompany company;

    private RetireAircraftController controller;
    private Aircraft aircraft;
    private final AircraftRegistration registration = new AircraftRegistration("CS-TQM");

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        controller = new RetireAircraftController(authz, aircraftRepository, flightRepository, flightPlanRepository);
        when(model.isEngineCertified("Turbofan")).thenReturn(true);
        when(model.carriesPassengers()).thenReturn(true);
        when(model.maxPassengerCapacity()).thenReturn(189);
        aircraft = new Aircraft(registration, model, company, "Turbofan",
                10, 20, 100, new CountryCode("PT"), OperationalStatus.ACTIVE);
    }

    @Test
    void ensureRetireSucceedsWhenNoPendingFlights() {
        when(aircraftRepository.ofIdentity(registration)).thenReturn(Optional.of(aircraft));
        when(flightRepository.existsPendingFlightsForAircraft(aircraft)).thenReturn(false);
        when(flightPlanRepository.existsPendingFlightPlansForAircraft(registration)).thenReturn(false);
        when(aircraftRepository.save(any(Aircraft.class))).thenAnswer(i -> i.getArgument(0));

        final Aircraft result = controller.retireAircraft(registration);

        assertEquals(OperationalStatus.RETIRED, result.status());
        verify(authz).ensureAuthenticatedUserHasAnyOf(
                AlSafeRoles.ADMIN, AlSafeRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR);
        verify(aircraftRepository).save(aircraft);
    }

    @Test
    void ensureRetireFailsWhenPendingFlightsExist() {
        when(aircraftRepository.ofIdentity(registration)).thenReturn(Optional.of(aircraft));
        when(flightRepository.existsPendingFlightsForAircraft(aircraft)).thenReturn(true);

        assertThrows(IllegalStateException.class, () -> controller.retireAircraft(registration));
        verify(aircraftRepository, never()).save(any());
    }

    @Test
    void ensureRetireFailsWhenPendingFlightPlansExist() {
        when(aircraftRepository.ofIdentity(registration)).thenReturn(Optional.of(aircraft));
        when(flightRepository.existsPendingFlightsForAircraft(aircraft)).thenReturn(false);
        when(flightPlanRepository.existsPendingFlightPlansForAircraft(registration)).thenReturn(true);

        assertThrows(IllegalStateException.class, () -> controller.retireAircraft(registration));
        verify(aircraftRepository, never()).save(any());
    }
}
