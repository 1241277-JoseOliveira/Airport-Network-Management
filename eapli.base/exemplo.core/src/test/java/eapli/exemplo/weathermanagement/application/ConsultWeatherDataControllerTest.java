package eapli.exemplo.weathermanagement.application;

import eapli.exemplo.aircontrolarea.domain.AirControlArea;
import eapli.exemplo.aircontrolarea.domain.AreaCode;
import eapli.exemplo.aircontrolarea.repositories.AirControlAreaRepository;
import eapli.exemplo.usermanagement.domain.AlSafeRoles;
import eapli.exemplo.weathermanagement.domain.AreaWeatherCondition;
import eapli.exemplo.weathermanagement.domain.WeatherData;
import eapli.exemplo.weathermanagement.dto.WeatherDataDTO;
import eapli.exemplo.weathermanagement.repositories.WeatherDataRepository;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link ConsultWeatherDataController}.
 *
 * Convention: Arrange / Act / Assert (AAA).
 */
@ExtendWith(MockitoExtension.class)
class ConsultWeatherDataControllerTest {

    @Mock private AuthorizationService authz;
    @Mock private WeatherDataRepository weatherRepo;
    @Mock private AirControlAreaRepository areaRepo;

    private ConsultWeatherDataController controller;

    private static final String AREA_CODE   = "121";
    private static final LocalDate DATE     = LocalDate.of(2026, 6, 22);

    @BeforeEach
    void setUp() {
        controller = new ConsultWeatherDataController(authz, weatherRepo, areaRepo);
    }

    // ── fixtures ─────────────────────────────────────────────────────────────

    private AirControlArea mockArea(final String code) {
        final AirControlArea area = mock(AirControlArea.class);
        when(area.areaCode()).thenReturn(new AreaCode(code));
        return area;
    }

    private WeatherData mockWeatherData(final String areaCode, final LocalDate date, final String source) {
        final WeatherData wd = mock(WeatherData.class);
        when(wd.areaCode()).thenReturn(new AreaCode(areaCode));
        when(wd.referenceDate()).thenReturn(date);
        when(wd.source()).thenReturn(source);
        when(wd.conditions()).thenReturn(Collections.emptyList());
        return wd;
    }

    // ── authorization ─────────────────────────────────────────────────────────

    @Test
    void ensureConsultRequiresAuthorization() {
        // Arrange
        doThrow(new IllegalStateException("Acesso Negado")).when(authz)
                .ensureAuthenticatedUserHasAnyOf(
                        AlSafeRoles.WEATHER_PERSON,
                        AlSafeRoles.PILOT,
                        AlSafeRoles.FLIGHT_CONTROL_OPERATOR);

        // Act + Assert
        assertThrows(IllegalStateException.class,
                () -> controller.consultWeatherData(AREA_CODE, DATE));

        verifyNoInteractions(weatherRepo);
    }

    // ── area validation ───────────────────────────────────────────────────────

    @Test
    void ensureFailsWhenAreaNotFound() {
        // Arrange
        when(areaRepo.findAll()).thenReturn(Collections.emptyList());

        // Act + Assert
        assertThrows(IllegalArgumentException.class,
                () -> controller.consultWeatherData(AREA_CODE, DATE));

        verifyNoInteractions(weatherRepo);
    }

    @Test
    void ensureFailsWhenAreaCodeDoesNotMatch() {
        // Arrange
        when(areaRepo.findAll()).thenReturn(List.of(mockArea("999")));

        // Act + Assert
        assertThrows(IllegalArgumentException.class,
                () -> controller.consultWeatherData(AREA_CODE, DATE));

        verifyNoInteractions(weatherRepo);
    }

    // ── empty result (AC5) ────────────────────────────────────────────────────

    @Test
    void ensureReturnsEmptyListWhenNoDataFound() {
        // Arrange
        when(areaRepo.findAll()).thenReturn(List.of(mockArea(AREA_CODE)));
        when(weatherRepo.findByAreaCodeAndDate(new AreaCode(AREA_CODE), DATE))
                .thenReturn(Collections.emptyList());

        // Act
        final List<WeatherDataDTO> result = controller.consultWeatherData(AREA_CODE, DATE);

        // Assert
        assertTrue(result.isEmpty());
    }

    // ── results found (AC4) ───────────────────────────────────────────────────

    @Test
    void ensureReturnsDTOsWhenDataFound() {
        // Arrange
        final WeatherData wd = mockWeatherData(AREA_CODE, DATE, "CW");
        when(areaRepo.findAll()).thenReturn(List.of(mockArea(AREA_CODE)));
        when(weatherRepo.findByAreaCodeAndDate(new AreaCode(AREA_CODE), DATE))
                .thenReturn(List.of(wd));

        // Act
        final List<WeatherDataDTO> result = controller.consultWeatherData(AREA_CODE, DATE);

        // Assert
        assertEquals(1, result.size());
        assertEquals(AREA_CODE, result.get(0).areaCode);
        assertEquals(DATE, result.get(0).referenceDate);
        assertEquals("CW", result.get(0).source);
    }

    @Test
    void ensureReturnsAllMatchingRecords() {
        // Arrange — two records for same area/date but different sources (AC7 of US042)
        final WeatherData cw = mockWeatherData(AREA_CODE, DATE, "CW");
        final WeatherData hp = mockWeatherData(AREA_CODE, DATE, "HP");
        when(areaRepo.findAll()).thenReturn(List.of(mockArea(AREA_CODE)));
        when(weatherRepo.findByAreaCodeAndDate(new AreaCode(AREA_CODE), DATE))
                .thenReturn(List.of(cw, hp));

        // Act
        final List<WeatherDataDTO> result = controller.consultWeatherData(AREA_CODE, DATE);

        // Assert
        assertEquals(2, result.size());
    }

    // ── read-only (AC6) ───────────────────────────────────────────────────────

    @Test
    void ensureNoDataIsModified() {
        // Arrange
        final WeatherData wd = mockWeatherData(AREA_CODE, DATE, "CW");
        when(areaRepo.findAll()).thenReturn(List.of(mockArea(AREA_CODE)));
        when(weatherRepo.findByAreaCodeAndDate(new AreaCode(AREA_CODE), DATE))
                .thenReturn(List.of(wd));

        // Act
        controller.consultWeatherData(AREA_CODE, DATE);

        // Assert — repository save is never called
        verify(weatherRepo, never()).save(any());
    }

    // ── DTO mapping ───────────────────────────────────────────────────────────

    @Test
    void ensureDTOFieldsAreMappedCorrectly() {
        // Arrange
        final WeatherData wd = mockWeatherData(AREA_CODE, DATE, "MANUAL");
        when(areaRepo.findAll()).thenReturn(List.of(mockArea(AREA_CODE)));
        when(weatherRepo.findByAreaCodeAndDate(new AreaCode(AREA_CODE), DATE))
                .thenReturn(List.of(wd));

        // Act
        final List<WeatherDataDTO> result = controller.consultWeatherData(AREA_CODE, DATE);

        // Assert
        final WeatherDataDTO dto = result.get(0);
        assertEquals(AREA_CODE, dto.areaCode);
        assertEquals(DATE, dto.referenceDate);
        assertEquals("MANUAL", dto.source);
        assertNotNull(dto.conditions);
    }
}
