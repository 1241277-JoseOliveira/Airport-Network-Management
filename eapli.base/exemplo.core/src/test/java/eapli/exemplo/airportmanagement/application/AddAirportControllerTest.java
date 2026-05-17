package eapli.exemplo.airportmanagement.application;

import eapli.exemplo.airportmanagement.domain.Airport;
import eapli.exemplo.airportmanagement.domain.IataCode;
import eapli.exemplo.airportmanagement.repositories.AirportRepository;
import eapli.exemplo.aircontrolarea.domain.AirControlArea;
import eapli.exemplo.aircontrolarea.domain.AreaCode;
import eapli.exemplo.aircontrolarea.domain.FuelCapacity;
import eapli.exemplo.aircontrolarea.repositories.AirControlAreaRepository;
import eapli.exemplo.airportmanagement.domain.Coordinates;
import eapli.exemplo.usermanagement.domain.AlSafeRoles;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.exceptions.UnauthorizedException;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AddAirportControllerTest {

    @Mock
    private AuthorizationService authz;

    @Mock
    private AirportRepository airportRepository;

    @Mock
    private AirControlAreaRepository airControlAreaRepository;

    @Mock
    private SystemUser systemUser;

    private AddAirportController controller;
    private AirControlArea area;

    @BeforeEach
    void setUp() {
        controller = new AddAirportController(authz, airportRepository, airControlAreaRepository);
        area = new AirControlArea(
                new AreaCode("EUR01"),
                List.of(
                        new Coordinates(40.0, -8.0),
                        new Coordinates(41.0, -8.0),
                        new Coordinates(40.5, -7.0)),
                new FuelCapacity(1000.0));
    }

    @Test
    void ensureAddAirportRequiresAuthorization() {
        when(airportRepository.save(any(Airport.class))).thenAnswer(i -> i.getArgument(0));

        controller.addAirport("OPO", "LPPR", "Francisco Sá Carneiro", "Porto", "PT",
                40.5, -7.5, 69.0, area);

        verify(authz).ensureAuthenticatedUserHasAnyOf(AlSafeRoles.BACKOFFICE_OPERATOR, AlSafeRoles.POWER_USER);
    }

    @Test
    void ensureAddAirportFailsWhenUnauthorized() {
        doThrow(new UnauthorizedException("denied", systemUser, AlSafeRoles.BACKOFFICE_OPERATOR))
                .when(authz).ensureAuthenticatedUserHasAnyOf(AlSafeRoles.BACKOFFICE_OPERATOR, AlSafeRoles.POWER_USER);

        assertThrows(UnauthorizedException.class, () ->
                controller.addAirport("OPO", "LPPR", "Airport", "Porto", "PT",
                        40.5, -7.5, 69.0, area));
        verify(airportRepository, never()).save(any());
    }

    @Test
    void ensureAddAirportSavesValidAirport() {
        when(airportRepository.save(any(Airport.class))).thenAnswer(i -> i.getArgument(0));

        final Airport result = controller.addAirport("opo", "lppr", "Francisco Sá Carneiro", "Porto", "pt",
                40.5, -7.5, 69.0, area);

        assertNotNull(result);
        assertEquals(new IataCode("OPO"), result.identity());
        assertEquals("LPPR", result.icaoCode().toString());
        assertEquals("EUR01", result.areaCode().toString());
        assertEquals(69.0, result.elevation().meters(), 0.0001);

        final ArgumentCaptor<Airport> captor = ArgumentCaptor.forClass(Airport.class);
        verify(airportRepository).save(captor.capture());
        assertEquals("OPO", captor.getValue().identity().toString());
    }

    @Test
    void ensureAddAirportRejectsCoordinatesOutsideAirControlArea() {
        final IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                controller.addAirport("OPO", "LPPR", "Airport", "Porto", "PT",
                        0.0, 0.0, 69.0, area));

        assertTrue(ex.getMessage().contains("Área de Controlo Aéreo"));
        verify(airportRepository, never()).save(any());
    }

    @Test
    void ensureAddAirportRejectsInvalidIataCode() {
        assertThrows(IllegalArgumentException.class, () ->
                controller.addAirport("OP", "LPPR", "Airport", "Porto", "PT",
                        40.5, -7.5, 69.0, area));
        verify(airportRepository, never()).save(any());
    }

    @Test
    void ensureAddAirportRejectsInvalidIcaoCode() {
        assertThrows(IllegalArgumentException.class, () ->
                controller.addAirport("OPO", "LP", "Airport", "Porto", "PT",
                        40.5, -7.5, 69.0, area));
        verify(airportRepository, never()).save(any());
    }

    @Test
    void ensureAddAirportRejectsInvalidCountryCode() {
        assertThrows(IllegalArgumentException.class, () ->
                controller.addAirport("OPO", "LPPR", "Airport", "Porto", "PRT",
                        40.5, -7.5, 69.0, area));
        verify(airportRepository, never()).save(any());
    }

    @Test
    void ensureAddAirportRejectsInvalidCoordinates() {
        assertThrows(IllegalArgumentException.class, () ->
                controller.addAirport("OPO", "LPPR", "Airport", "Porto", "PT",
                        91.0, -7.5, 69.0, area));
        verify(airportRepository, never()).save(any());
    }

    @Test
    void ensureAddAirportRejectsInvalidElevation() {
        assertThrows(IllegalArgumentException.class, () ->
                controller.addAirport("OPO", "LPPR", "Airport", "Porto", "PT",
                        40.5, -7.5, 10000.0, area));
        verify(airportRepository, never()).save(any());
    }

    @Test
    void ensureAirControlAreasDelegatesToRepository() {
        when(airControlAreaRepository.findAll()).thenReturn(List.of(area));

        final Iterable<AirControlArea> result = controller.airControlAreas();

        verify(airControlAreaRepository).findAll();
        assertEquals(1, ((List<AirControlArea>) result).size());
        verify(authz, never()).ensureAuthenticatedUserHasAnyOf(any());
    }
}
