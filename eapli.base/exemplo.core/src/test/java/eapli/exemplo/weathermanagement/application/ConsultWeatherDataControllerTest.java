package eapli.exemplo.weathermanagement.application;

import eapli.exemplo.aircontrolarea.domain.AirControlArea;
import eapli.exemplo.aircontrolarea.domain.AreaCode;
import eapli.exemplo.aircontrolarea.repositories.AirControlAreaRepository;
import eapli.exemplo.usermanagement.domain.AlSafeRoles;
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
    @Mock private eapli.exemplo.weathermanagement.repositories.WindRecordRepository windRepo;

    private ConsultWeatherDataController controller;

    // AreaCode format: 3 uppercase letters + 2 digits (e.g. EUR01)
    private static final String AREA_CODE_STR = "EUR01";
    private static final LocalDate DATE        = LocalDate.of(2026, 6, 22);

    @BeforeEach
    void setUp() {
        controller = new ConsultWeatherDataController(authz, weatherRepo, areaRepo, windRepo);
    }

    // ── fixtures ──────────────────────────────────────────────────────────────

    /**
     * Creates a mock AirControlArea whose areaCode().toString() returns the given string.
     * The AreaCode instance is created BEFORE being passed to when(), avoiding
     * UnfinishedStubbingException caused by calling methods inside when().
     */
    private AirControlArea mockArea(final String codeStr) {
        final AirControlArea area = mock(AirControlArea.class);
        final AreaCode areaCode = mock(AreaCode.class);
        // stub toString() separately, before passing to when()
        doReturn(codeStr).when(areaCode).toString();
        doReturn(areaCode).when(area).areaCode();
        return area;
    }

    private WeatherData mockWeatherData(final String codeStr, final LocalDate date, final String source) {
        final WeatherData wd = mock(WeatherData.class);
        final AreaCode areaCode = mock(AreaCode.class);
        doReturn(codeStr).when(areaCode).toString();
        doReturn(areaCode).when(wd).areaCode();
        doReturn(date).when(wd).referenceDate();
        doReturn(source).when(wd).source();
        doReturn(Collections.emptyList()).when(wd).conditions();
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
                () -> controller.consultWeatherData(AREA_CODE_STR, DATE));

        verifyNoInteractions(weatherRepo);
    }

    // ── area validation ───────────────────────────────────────────────────────

    @Test
    void ensureFailsWhenAreaNotFound() {
        // Arrange
        doReturn(Collections.emptyList()).when(areaRepo).findAll();

        // Act + Assert
        assertThrows(IllegalArgumentException.class,
                () -> controller.consultWeatherData(AREA_CODE_STR, DATE));

        verifyNoInteractions(weatherRepo);
    }

    @Test
    void ensureFailsWhenAreaCodeDoesNotMatch() {
        // Arrange
        doReturn(List.of(mockArea("LIS01"))).when(areaRepo).findAll();

        // Act + Assert
        assertThrows(IllegalArgumentException.class,
                () -> controller.consultWeatherData(AREA_CODE_STR, DATE));

        verifyNoInteractions(weatherRepo);
    }

    // ── empty result (AC5) ────────────────────────────────────────────────────

    @Test
    void ensureReturnsEmptyListWhenNoDataFound() {
        // Arrange
        doReturn(List.of(mockArea(AREA_CODE_STR))).when(areaRepo).findAll();
        doReturn(Collections.emptyList()).when(weatherRepo).findByAreaCodeAndDate(any(AreaCode.class), eq(DATE));

        // Act
        final List<WeatherDataDTO> result = controller.consultWeatherData(AREA_CODE_STR, DATE);

        // Assert
        assertTrue(result.isEmpty());
    }

    // ── results found (AC4) ───────────────────────────────────────────────────

    @Test
    void ensureReturnsDTOsWhenDataFound() {
        // Arrange
        final WeatherData wd = mockWeatherData(AREA_CODE_STR, DATE, "CW");
        doReturn(List.of(mockArea(AREA_CODE_STR))).when(areaRepo).findAll();
        doReturn(List.of(wd)).when(weatherRepo).findByAreaCodeAndDate(any(AreaCode.class), eq(DATE));

        // Act
        final List<WeatherDataDTO> result = controller.consultWeatherData(AREA_CODE_STR, DATE);

        // Assert
        assertEquals(1, result.size());
        assertEquals(AREA_CODE_STR, result.get(0).areaCode);
        assertEquals(DATE, result.get(0).referenceDate);
        assertEquals("CW", result.get(0).source);
    }

    @Test
    void ensureReturnsAllMatchingRecords() {
        // Arrange — two records for same area/date, different sources
        final WeatherData cw = mockWeatherData(AREA_CODE_STR, DATE, "CW");
        final WeatherData hp = mockWeatherData(AREA_CODE_STR, DATE, "HP");
        doReturn(List.of(mockArea(AREA_CODE_STR))).when(areaRepo).findAll();
        doReturn(List.of(cw, hp)).when(weatherRepo).findByAreaCodeAndDate(any(AreaCode.class), eq(DATE));

        // Act
        final List<WeatherDataDTO> result = controller.consultWeatherData(AREA_CODE_STR, DATE);

        // Assert
        assertEquals(2, result.size());
    }

    // ── read-only (AC6) ───────────────────────────────────────────────────────

    @Test
    void ensureNoDataIsModified() {
        // Arrange
        doReturn(List.of(mockArea(AREA_CODE_STR))).when(areaRepo).findAll();
        doReturn(Collections.emptyList()).when(weatherRepo).findByAreaCodeAndDate(any(AreaCode.class), eq(DATE));

        // Act
        controller.consultWeatherData(AREA_CODE_STR, DATE);

        // Assert — repository save is never called
        verify(weatherRepo, never()).save(any());
    }

    // ── DTO mapping ───────────────────────────────────────────────────────────

    @Test
    void ensureDTOFieldsAreMappedCorrectly() {
        // Arrange
        final WeatherData wd = mockWeatherData(AREA_CODE_STR, DATE, "MANUAL");
        doReturn(List.of(mockArea(AREA_CODE_STR))).when(areaRepo).findAll();
        doReturn(List.of(wd)).when(weatherRepo).findByAreaCodeAndDate(any(AreaCode.class), eq(DATE));

        // Act
        final List<WeatherDataDTO> result = controller.consultWeatherData(AREA_CODE_STR, DATE);

        // Assert
        final WeatherDataDTO dto = result.get(0);
        assertEquals(AREA_CODE_STR, dto.areaCode);
        assertEquals(DATE, dto.referenceDate);
        assertEquals("MANUAL", dto.source);
        assertNotNull(dto.conditions);
    }
}