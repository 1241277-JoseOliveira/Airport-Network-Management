package eapli.exemplo.weathermanagement.domain;

import eapli.exemplo.aircontrolarea.domain.AirControlArea;
import eapli.exemplo.aircontrolarea.domain.AreaCode;
import eapli.exemplo.aircontrolarea.domain.FuelCapacity;
import eapli.exemplo.aircontrolarea.repositories.AirControlAreaRepository;
import eapli.exemplo.airportmanagement.domain.Coordinates;
import eapli.exemplo.weathermanagement.application.BulkImportResult;
import eapli.exemplo.weathermanagement.repositories.WeatherDataRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link WeatherDataRegistrationService}.
 *
 * Convention: Arrange / Act / Assert (AAA).
 */
@ExtendWith(MockitoExtension.class)
class WeatherDataRegistrationServiceTest {

    @Mock
    private WeatherDataRepository weatherRepository;

    @Mock
    private AirControlAreaRepository areaRepository;

    private WeatherDataRegistrationService service;
    private WeatherData validData;
    private AirControlArea existingArea;

    @BeforeEach
    void setUp() {
        service = new WeatherDataRegistrationService(weatherRepository, areaRepository);

        existingArea = new AirControlArea(
                new AreaCode("EUR01"),
                List.of(
                        new Coordinates(40.0, -8.0),
                        new Coordinates(41.0, -8.0),
                        new Coordinates(40.5, -7.0)),
                new FuelCapacity(1000.0));

        validData = new WeatherData(
                new AreaCode("EUR01"),
                LocalDate.of(2026, 5, 15),
                "BULK_IMPORT",
                List.of(new AreaWeatherCondition(
                        new WindCondition(5.0, 180.0),
                        new Visibility(10.0),
                        new Precipitation(PrecipitationType.NONE, 0.0),
                        new Temperature(15.0))));
    }

    // -------------------------------------------------------------------------

    @Test
    void ensureDuplicateRecordDoesNotCallSaveAndIncrementsSkipped() {
        // Arrange
        when(areaRepository.findAll()).thenReturn(List.of(existingArea));
        when(weatherRepository.existsByAreaCodeAndReferenceDateAndSource(
                eq("EUR01"), eq(LocalDate.of(2026, 5, 15)), eq("BULK_IMPORT")))
                .thenReturn(true);

        final BulkImportResult result = new BulkImportResult();

        // Act
        service.registerWeatherData(validData, result);

        // Assert
        verify(weatherRepository, never()).save(any());
        assertEquals(0, result.success());
        assertEquals(1, result.skipped());
        assertEquals(0, result.errors());
    }

    @Test
    void ensureNonExistentAreaDoesNotCallSaveAndAddsError() {
        // Arrange — area repository returns no areas
        when(areaRepository.findAll()).thenReturn(List.of());

        final BulkImportResult result = new BulkImportResult();

        // Act
        service.registerWeatherData(validData, result);

        // Assert
        verify(weatherRepository, never()).save(any());
        verify(weatherRepository, never()).existsByAreaCodeAndReferenceDateAndSource(
                anyString(), any(), anyString());
        assertEquals(0, result.success());
        assertEquals(0, result.skipped());
        assertEquals(1, result.errors());
    }

    @Test
    void ensureValidNonDuplicateRecordCallsSaveAndReturnsSuccess() {
        // Arrange
        when(areaRepository.findAll()).thenReturn(List.of(existingArea));
        when(weatherRepository.existsByAreaCodeAndReferenceDateAndSource(
                eq("EUR01"), eq(LocalDate.of(2026, 5, 15)), eq("BULK_IMPORT")))
                .thenReturn(false);
        when(weatherRepository.save(any(WeatherData.class))).thenAnswer(i -> i.getArgument(0));

        final BulkImportResult result = new BulkImportResult();

        // Act
        service.registerWeatherData(validData, result);

        // Assert
        verify(weatherRepository).save(validData);
        assertEquals(1, result.success());
        assertEquals(0, result.skipped());
        assertEquals(0, result.errors());
    }
}
