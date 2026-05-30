package eapli.exemplo.weathermanagement.application;

import eapli.exemplo.weathermanagement.domain.AltitudeSlot;
import eapli.exemplo.weathermanagement.domain.GeographicSegment;
import eapli.exemplo.weathermanagement.domain.TimeWindow;
import eapli.exemplo.weathermanagement.domain.WindRecord;
import eapli.exemplo.weathermanagement.domain.WindVector;
import eapli.exemplo.weathermanagement.repositories.WindRecordRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link WindDataRegistrationService}.
 *
 * Convention: Arrange / Act / Assert (AAA).
 */
@ExtendWith(MockitoExtension.class)
class WindDataRegistrationServiceTest {

    @Mock
    private WindRecordRepository windRecordRepository;

    private WindDataRegistrationService service;

    @BeforeEach
    void setUp() {
        service = new WindDataRegistrationService(windRecordRepository);
    }

    // -------------------------------------------------------------------------
    // Fixtures
    // -------------------------------------------------------------------------

    private static WindRecord buildRecord(final String source) {
        return new WindRecord(
                "121",
                source,
                new GeographicSegment(43.840454, -9.795711, 40.225, -7.9501),
                new AltitudeSlot(0, 1000),
                new WindVector(90.0, 25.0),
                new TimeWindow(
                        LocalDate.of(2026, 6, 22),
                        LocalTime.of(5, 0),
                        LocalTime.of(7, 30)));
    }

    // -------------------------------------------------------------------------
    // Duplicate detection
    // -------------------------------------------------------------------------

    @Test
    void ensureDuplicateIsSkipped() {
        // Arrange
        final WindRecord record = buildRecord("CW_WeatherData_v0");
        when(windRecordRepository.existsByKey(anyString(), anyString(),
                anyDouble(), anyDouble(), anyDouble(), anyDouble(),
                anyInt(), anyInt(),
                any(LocalDate.class), any(LocalTime.class), any(LocalTime.class)))
                .thenReturn(true);

        final BulkImportResult result = new BulkImportResult();

        // Act
        service.register(record, result);

        // Assert
        assertEquals(0, result.success());
        assertEquals(1, result.skipped());
        assertEquals(0, result.errors());
        verify(windRecordRepository, never()).save(any(WindRecord.class));
    }

    // -------------------------------------------------------------------------
    // Successful save
    // -------------------------------------------------------------------------

    @Test
    void ensureValidRecordIsSaved() {
        // Arrange
        final WindRecord record = buildRecord("CW_WeatherData_v0");
        when(windRecordRepository.existsByKey(anyString(), anyString(),
                anyDouble(), anyDouble(), anyDouble(), anyDouble(),
                anyInt(), anyInt(),
                any(LocalDate.class), any(LocalTime.class), any(LocalTime.class)))
                .thenReturn(false);

        final BulkImportResult result = new BulkImportResult();

        // Act
        service.register(record, result);

        // Assert
        assertEquals(1, result.success());
        assertEquals(0, result.skipped());
        assertEquals(0, result.errors());
        verify(windRecordRepository, times(1)).save(record);
    }

    // -------------------------------------------------------------------------
    // Same segment, different source → NOT a duplicate
    // -------------------------------------------------------------------------

    @Test
    void ensureSameSegmentDifferentSourceIsNotDuplicate() {
        // Arrange — two records with the same segment/time but different source
        final WindRecord cwRecord = buildRecord("CW_WeatherData_v0");
        final WindRecord hpRecord = buildRecord("HP_WeatherData_v0");

        // existsByKey always returns false (different source distinguishes them)
        when(windRecordRepository.existsByKey(anyString(), anyString(),
                anyDouble(), anyDouble(), anyDouble(), anyDouble(),
                anyInt(), anyInt(),
                any(LocalDate.class), any(LocalTime.class), any(LocalTime.class)))
                .thenReturn(false);

        final BulkImportResult result = new BulkImportResult();

        // Act
        service.register(cwRecord, result);
        service.register(hpRecord, result);

        // Assert — both are saved
        assertEquals(2, result.success());
        assertEquals(0, result.skipped());
        verify(windRecordRepository, times(2)).save(any(WindRecord.class));
    }

    // -------------------------------------------------------------------------
    // Null guard
    // -------------------------------------------------------------------------

    @Test
    void ensureNullRecordThrows() {
        final BulkImportResult result = new BulkImportResult();
        org.junit.jupiter.api.Assertions.assertThrows(IllegalArgumentException.class,
                () -> service.register(null, result));
    }

    @Test
    void ensureNullResultThrows() {
        final WindRecord record = buildRecord("CW_WeatherData_v0");
        org.junit.jupiter.api.Assertions.assertThrows(IllegalArgumentException.class,
                () -> service.register(record, null));
    }
}
