package eapli.exemplo.weathermanagement.application;

import eapli.exemplo.aircontrolarea.domain.AirControlArea;
import eapli.exemplo.aircontrolarea.domain.AreaCode;
import eapli.exemplo.aircontrolarea.domain.FuelCapacity;
import eapli.exemplo.aircontrolarea.repositories.AirControlAreaRepository;
import eapli.exemplo.airportmanagement.domain.Coordinates;
import eapli.exemplo.usermanagement.domain.AlSafeRoles;
import eapli.exemplo.weathermanagement.domain.PrecipitationType;
import eapli.exemplo.weathermanagement.domain.WeatherData;
import eapli.exemplo.weathermanagement.repositories.WeatherDataRepository;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RegisterWeatherDataControllerTest {

    @Mock
    private AuthorizationService authz;
    @Mock
    private WeatherDataRepository weatherRepository;
    @Mock
    private AirControlAreaRepository areaRepository;

    private RegisterWeatherDataController controller;
    private AirControlArea area;

    @BeforeEach
    void setUp() {
        controller = new RegisterWeatherDataController(authz, weatherRepository, areaRepository);
        area = new AirControlArea(
                new AreaCode("EUR01"),
                List.of(new Coordinates(40.0, -8.0), new Coordinates(41.0, -8.0), new Coordinates(40.5, -7.0)),
                new FuelCapacity(1000.0));
    }

    @Test
    void ensureRegisterRequiresAuthorization() {
        when(areaRepository.findAll()).thenReturn(List.of(area));
        when(weatherRepository.existsByAreaCodeAndReferenceDateAndSource(any(), any(), any())).thenReturn(false);
        when(weatherRepository.save(any(WeatherData.class))).thenAnswer(i -> i.getArgument(0));

        controller.registerWeatherData("EUR01", LocalDate.now(), "MANUAL",
                5, 180, 10, PrecipitationType.NONE, 0, 15);

        verify(authz).ensureAuthenticatedUserHasAnyOf(AlSafeRoles.BACKOFFICE_OPERATOR, AlSafeRoles.WEATHER_PERSON, AlSafeRoles.POWER_USER);
    }

    @Test
    void ensureRegisterFailsIfAreaDoesNotExist() {
        when(areaRepository.findAll()).thenReturn(List.of());

        assertThrows(IllegalArgumentException.class, () ->
                controller.registerWeatherData("EUR01", LocalDate.now(), "MANUAL",
                        5, 180, 10, PrecipitationType.NONE, 0, 15));
    }

    @Test
    void ensureRegisterFailsIfDuplicateEntry() {
        when(areaRepository.findAll()).thenReturn(List.of(area));
        when(weatherRepository.existsByAreaCodeAndReferenceDateAndSource("EUR01", LocalDate.of(2026, 1, 1), "MANUAL"))
                .thenReturn(true);

        assertThrows(IllegalArgumentException.class, () ->
                controller.registerWeatherData("EUR01", LocalDate.of(2026, 1, 1), "MANUAL",
                        5, 180, 10, PrecipitationType.NONE, 0, 15));
    }

    @Test
    void ensureSameAreaAllowsDifferentDates() {
        when(areaRepository.findAll()).thenReturn(List.of(area));
        when(weatherRepository.existsByAreaCodeAndReferenceDateAndSource(any(), any(), any())).thenReturn(false);
        when(weatherRepository.save(any(WeatherData.class))).thenAnswer(i -> i.getArgument(0));

        controller.registerWeatherData("EUR01", LocalDate.of(2026, 5, 15), "MANUAL",
                5, 180, 10, PrecipitationType.NONE, 0, 15);
        controller.registerWeatherData("EUR01", LocalDate.of(2026, 5, 16), "MANUAL",
                6, 200, 12, PrecipitationType.RAIN, 1, 14);

        verify(weatherRepository, times(2)).save(any(WeatherData.class));
    }

    @Test
    void ensureRegisterSucceeds() {
        when(areaRepository.findAll()).thenReturn(List.of(area));
        when(weatherRepository.existsByAreaCodeAndReferenceDateAndSource(any(), any(), any())).thenReturn(false);
        when(weatherRepository.save(any(WeatherData.class))).thenAnswer(i -> i.getArgument(0));

        final WeatherData result = controller.registerWeatherData(
                "EUR01", LocalDate.of(2026, 5, 15), "MANUAL",
                5, 180, 10, PrecipitationType.RAIN, 2.5, 12);

        assertNotNull(result);
        assertEquals("EUR01", result.areaCode().toString());
        verify(weatherRepository).save(any(WeatherData.class));
    }
}
