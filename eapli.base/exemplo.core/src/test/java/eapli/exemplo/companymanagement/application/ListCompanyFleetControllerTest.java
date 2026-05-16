package eapli.exemplo.companymanagement.application;

import eapli.exemplo.aircraftmanagement.domain.Aircraft;
import eapli.exemplo.aircraftmanagement.repositories.AircraftRepository;
import eapli.exemplo.companymanagement.domain.AirTransportCompany;
import eapli.exemplo.companymanagement.domain.IataCode;
import eapli.exemplo.companymanagement.repositories.AirTransportCompanyRepository;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ListCompanyFleetControllerTest {

    @Mock
    private AuthorizationService authz;
    @Mock
    private AircraftRepository aircraftRepo;
    @Mock
    private AirTransportCompanyRepository companyRepo;

    private ListCompanyFleetController controller;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        controller = new ListCompanyFleetController(authz, aircraftRepo, companyRepo);
    }

    @Test
    void shouldListFleetSuccessfully() {
        IataCode code = mock(IataCode.class);

        AirTransportCompany company = mock(AirTransportCompany.class);

        Aircraft aircraft1 = mock(Aircraft.class);
        Aircraft aircraft2 = mock(Aircraft.class);
        Aircraft aircraftOther = mock(Aircraft.class);

        when(companyRepo.ofIdentity(code)).thenReturn(Optional.of(company));

        when(aircraft1.company()).thenReturn(company);
        when(aircraft2.company()).thenReturn(company);

        AirTransportCompany otherCompany = mock(AirTransportCompany.class);
        when(aircraftOther.company()).thenReturn(otherCompany);

        when(aircraftRepo.findAll()).thenReturn(Arrays.asList(aircraft1, aircraft2, aircraftOther));

        Map.Entry<String, List<Aircraft>> result = controller.ListCompanyFleet(code);

        assertEquals(2, result.getValue().size());

        assertTrue(result.getValue().contains(aircraft1));
        assertTrue(result.getValue().contains(aircraft2));
        assertFalse(result.getValue().contains(aircraftOther));
    }

    @Test
    void shouldThrowExceptionWhenCompanyDoesNotExist() {
        IataCode code = mock(IataCode.class);

        when(companyRepo.ofIdentity(code)).thenReturn(Optional.empty());

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> controller.ListCompanyFleet(code)
        );

        assertTrue(ex.getMessage().contains("does not exist"));
    }

    @Test
    void shouldReturnEmptyFleetWhenNoAircraftExist() {
        IataCode code = mock(IataCode.class);

        AirTransportCompany company = mock(AirTransportCompany.class);

        when(companyRepo.ofIdentity(code)).thenReturn(Optional.of(company));
        when(aircraftRepo.findAll()).thenReturn(Collections.emptyList());

        Map.Entry<String, List<Aircraft>> result = controller.ListCompanyFleet(code);

        assertTrue(result.getValue().isEmpty());
    }

    @Test
    void shouldReturnEmptyFleetWhenCompanyHasNoAircraft() {
        // Arrange
        IataCode code = mock(IataCode.class);

        AirTransportCompany company = mock(AirTransportCompany.class);
        AirTransportCompany otherCompany = mock(AirTransportCompany.class);

        Aircraft aircraft1 = mock(Aircraft.class);
        Aircraft aircraft2 = mock(Aircraft.class);

        when(companyRepo.ofIdentity(code)).thenReturn(Optional.of(company));

        when(aircraft1.company()).thenReturn(otherCompany);
        when(aircraft2.company()).thenReturn(otherCompany);

        when(aircraftRepo.findAll()).thenReturn(Arrays.asList(aircraft1, aircraft2));

        Map.Entry<String, List<Aircraft>> result = controller.ListCompanyFleet(code);

        assertTrue(result.getValue().isEmpty());
    }
}