package eapli.exemplo.companymanagement.application;

import eapli.exemplo.aircraftmanagement.domain.Aircraft;
import eapli.exemplo.aircraftmanagement.domain.AircraftModel;
import eapli.exemplo.aircraftmanagement.repositories.AircraftRepository;
import eapli.exemplo.companymanagement.domain.AirTransportCompany;
import eapli.exemplo.companymanagement.domain.IataCode;
import eapli.exemplo.companymanagement.repositories.AirTransportCompanyRepository;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ListCompanyFleetControllerTest {

    private AuthorizationService authz;
    private AircraftRepository aircraftRepo;
    private AirTransportCompanyRepository companyRepo;

    private ListCompanyFleetController controller;

    private AirTransportCompany company;
    private IataCode iataCode;

    @BeforeEach
    void setUp() {
        authz = mock(AuthorizationService.class);
        aircraftRepo = mock(AircraftRepository.class);
        companyRepo = mock(AirTransportCompanyRepository.class);

        controller = new ListCompanyFleetController(authz, aircraftRepo, companyRepo);

        iataCode = mock(IataCode.class);
        company = mock(AirTransportCompany.class);
    }

    @Test
    void ensureListAllAircraftFromCompany() {
        Aircraft aircraft1 = mock(Aircraft.class);
        Aircraft aircraft2 = mock(Aircraft.class);
        Aircraft aircraftOther = mock(Aircraft.class);

        when(companyRepo.ofIdentity(iataCode)).thenReturn(Optional.of(company));

        when(aircraftRepo.findAll()).thenReturn(List.of(aircraft1, aircraft2, aircraftOther));

        when(aircraft1.company()).thenReturn(company);
        when(aircraft2.company()).thenReturn(company);

        AirTransportCompany otherCompany = mock(AirTransportCompany.class);
        when(aircraftOther.company()).thenReturn(otherCompany);

        when(company.sameAs(company)).thenReturn(true);
        when(otherCompany.sameAs(company)).thenReturn(false);

        Map.Entry<String, List<Aircraft>> result = controller.ListCompanyFleet(iataCode);

        assertEquals(2, result.getValue().size());
        assertTrue(result.getValue().contains(aircraft1));
        assertTrue(result.getValue().contains(aircraft2));

        verify(authz).ensureAuthenticatedUserHasAnyOf(any());
    }

    @Test
    void ensureThrowWhenCompanyDoesNotExist() {
        when(companyRepo.ofIdentity(iataCode)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> controller.ListCompanyFleet(iataCode));
    }

    @Test
    void ensureReturnEmptyFleetWhenNoAircraftExist() {
        when(companyRepo.ofIdentity(iataCode)).thenReturn(Optional.of(company));

        when(aircraftRepo.findAll()).thenReturn(List.of());

        Map.Entry<String, List<Aircraft>> result = controller.ListCompanyFleet(iataCode);

        assertTrue(result.getValue().isEmpty());
    }

    @Test
    void ensureFilterByModel() {
        Aircraft aircraft = mock(Aircraft.class);
        AircraftModel model = mock(AircraftModel.class);

        when(companyRepo.ofIdentity(iataCode)).thenReturn(Optional.of(company));

        when(aircraftRepo.findAll()).thenReturn(List.of(aircraft));

        when(aircraft.company()).thenReturn(company);

        when(company.sameAs(company)).thenReturn(true);

        when(aircraft.model()).thenReturn(model);
        when(model.sameAs(model)).thenReturn(true);

        Map.Entry<String, List<Aircraft>> result = controller.ListCompanyFleet(iataCode, 1, model);

        assertEquals(1, result.getValue().size());
    }

    @Test
    void ensureFilterByManufacturer() {
        Aircraft aircraft = mock(Aircraft.class);
        AircraftModel model = mock(AircraftModel.class);

        when(companyRepo.ofIdentity(iataCode)).thenReturn(Optional.of(company));

        when(aircraftRepo.findAll()).thenReturn(List.of(aircraft));

        when(aircraft.company()).thenReturn(company);
        when(company.sameAs(company)).thenReturn(true);

        when(aircraft.model()).thenReturn(model);
        when(model.manufacturer()).thenReturn("Airbus");

        Map.Entry<String, List<Aircraft>> result = controller.ListCompanyFleet(iataCode, 2, "Airbus");

        assertEquals(1, result.getValue().size());
    }

    @Test
    void ensureFilterByPassengerCapacity() {
        Aircraft aircraft = mock(Aircraft.class);
        AircraftModel model = mock(AircraftModel.class);

        when(companyRepo.ofIdentity(iataCode)).thenReturn(Optional.of(company));

        when(aircraftRepo.findAll()).thenReturn(List.of(aircraft));

        when(aircraft.company()).thenReturn(company);
        when(company.sameAs(company)).thenReturn(true);

        when(aircraft.model()).thenReturn(model);
        when(model.maxPassengerCapacity()).thenReturn(180);

        Map.Entry<String, List<Aircraft>> result = controller.ListCompanyFleet(iataCode, 3, 180);

        assertEquals(1, result.getValue().size());
    }

    @Test
    void ensureReturnEmptyFleetWhenFilterDoesNotMatch() {
        Aircraft aircraft = mock(Aircraft.class);
        AircraftModel model = mock(AircraftModel.class);

        when(companyRepo.ofIdentity(iataCode)).thenReturn(Optional.of(company));

        when(aircraftRepo.findAll()).thenReturn(List.of(aircraft));

        when(aircraft.company()).thenReturn(company);
        when(company.sameAs(company)).thenReturn(true);

        when(aircraft.model()).thenReturn(model);
        when(model.maxPassengerCapacity()).thenReturn(180);

        Map.Entry<String, List<Aircraft>> result = controller.ListCompanyFleet(iataCode, 3, 200);

        assertTrue(result.getValue().isEmpty());
    }
}