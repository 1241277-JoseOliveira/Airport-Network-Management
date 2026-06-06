package eapli.exemplo.flightmanagement.application;

import eapli.exemplo.aircontrolarea.domain.AreaCode;
import eapli.exemplo.aircraftmanagement.domain.*;
import eapli.exemplo.aircraftmanagement.repositories.AircraftRepository;
import eapli.exemplo.airportmanagement.domain.*;
import eapli.exemplo.companymanagement.domain.AirTransportCompany;
import eapli.exemplo.flightmanagement.domain.Flight;
import eapli.exemplo.flightmanagement.domain.FlightStatus;
import eapli.exemplo.flightmanagement.repositories.FlightRepository;
import eapli.exemplo.flightplanmanagement.domain.FlightRoute;
import eapli.exemplo.flightplanmanagement.domain.RouteDesignator;
import eapli.exemplo.usermanagement.domain.AlSafeRoles;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class CreateFlightControllerTest {

    @Mock private AuthorizationService authz;
    @Mock private AircraftRepository aircraftRepository;
    @Mock private FlightRepository flightRepository;
    @Mock private AircraftModel model;
    @Mock private AirTransportCompany company;

    private CreateFlightController controller;
    private Aircraft activeAircraft;
    private Aircraft retiredAircraft;
    private final AircraftRegistration registration = new AircraftRegistration("CS-TQM");

    private final Airport startAirport = new Airport(
            new IataCode("POR"),
            new IcaoCode("PORT"),
            new AirportLocation("Aeroporto", "Porto", new CountryCode("PT")),
            new Coordinates(40, -5),
            new Elevation(10),
            new AreaCode("EUR01"));

    private final Airport endAirport = new Airport(
            new IataCode("PAR"),
            new IcaoCode("PART"),
            new AirportLocation("Aeroporto 2", "Porto", new CountryCode("PT")),
            new Coordinates(10, -20),
            new Elevation(15),
            new AreaCode("EUR01"));

    private final FlightRoute route = new FlightRoute(new RouteDesignator("TP12"), startAirport, endAirport);

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        controller = new CreateFlightController(authz, aircraftRepository, flightRepository);
        when(model.isEngineCertified("Turbofan")).thenReturn(true);
        when(model.carriesPassengers()).thenReturn(true);
        when(model.maxPassengerCapacity()).thenReturn(189);
        activeAircraft = new Aircraft(registration, model, company, "Turbofan",
                10, 20, 100, new CountryCode("PT"), OperationalStatus.ACTIVE);
        retiredAircraft = new Aircraft(new AircraftRegistration("CS-RET"),
                model, company, "Turbofan", 10, 20, 100, new CountryCode("PT"), OperationalStatus.ACTIVE);
        retiredAircraft.retire();
    }

    @Test
    void ensureCreateFlightSucceedsForActiveAircraft() {
        when(aircraftRepository.ofIdentity(registration)).thenReturn(Optional.of(activeAircraft));
        when(flightRepository.save(any(Flight.class))).thenAnswer(i -> i.getArgument(0));

        final Flight flight = controller.createFlight(registration, route, LocalDateTime.of(2026, 6, 1, 10, 0));

        assertEquals(FlightStatus.PENDING, flight.status());
        verify(authz).ensureAuthenticatedUserHasAnyOf(
                AlSafeRoles.ADMIN, AlSafeRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR);
    }

    @Test
    void ensureCreateFlightFailsForRetiredAircraft() {
        when(aircraftRepository.ofIdentity(registration)).thenReturn(Optional.of(retiredAircraft));

        assertThrows(IllegalStateException.class,
                () -> controller.createFlight(registration, route, LocalDateTime.of(2026, 6, 1, 10, 0)));
        verify(flightRepository, never()).save(any());
    }
}
