package eapli.exemplo.weathermanagement.domain;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link WindRecord}.
 */
class WindRecordTest {

    // -------------------------------------------------------------------------
    // Test fixtures
    // -------------------------------------------------------------------------

    private static final String ACA_CODE = "121";
    private static final String SOURCE   = "CW_WeatherData_v0";

    private static GeographicSegment validSegment() {
        return new GeographicSegment(43.840454, -9.795711, 40.225, -7.9501);
    }

    private static AltitudeSlot validAltitudeSlot() {
        return new AltitudeSlot(0, 1000);
    }

    private static WindVector validWind() {
        return new WindVector(90.0, 25.0);
    }

    private static TimeWindow validTimeWindow() {
        return new TimeWindow(
                LocalDate.of(2026, 6, 22),
                LocalTime.of(5, 0),
                LocalTime.of(7, 30));
    }

    // -------------------------------------------------------------------------
    // Valid creation
    // -------------------------------------------------------------------------

    @Test
    void ensureValidWindRecordIsCreated() {
        // Arrange + Act
        final WindRecord record = new WindRecord(
                ACA_CODE, SOURCE,
                validSegment(), validAltitudeSlot(), validWind(), validTimeWindow());

        // Assert
        assertEquals(ACA_CODE,        record.acaCode());
        assertEquals(SOURCE,          record.source());
        assertNotNull(record.segment());
        assertNotNull(record.altitudeSlot());
        assertNotNull(record.wind());
        assertNotNull(record.timeWindow());
    }

    // -------------------------------------------------------------------------
    // acaCode validation
    // -------------------------------------------------------------------------

    @Test
    void ensureAcaCodeCannotBeNull() {
        // Arrange + Act + Assert
        assertThrows(IllegalArgumentException.class,
                () -> new WindRecord(null, SOURCE,
                        validSegment(), validAltitudeSlot(), validWind(), validTimeWindow()));
    }

    @Test
    void ensureAcaCodeCannotBeEmpty() {
        // Arrange + Act + Assert
        assertThrows(IllegalArgumentException.class,
                () -> new WindRecord("  ", SOURCE,
                        validSegment(), validAltitudeSlot(), validWind(), validTimeWindow()));
    }

    // -------------------------------------------------------------------------
    // source validation
    // -------------------------------------------------------------------------

    @Test
    void ensureSourceCannotBeNull() {
        // Arrange + Act + Assert
        assertThrows(IllegalArgumentException.class,
                () -> new WindRecord(ACA_CODE, null,
                        validSegment(), validAltitudeSlot(), validWind(), validTimeWindow()));
    }

    @Test
    void ensureSourceCannotBeEmpty() {
        // Arrange + Act + Assert
        assertThrows(IllegalArgumentException.class,
                () -> new WindRecord(ACA_CODE, "",
                        validSegment(), validAltitudeSlot(), validWind(), validTimeWindow()));
    }

    // -------------------------------------------------------------------------
    // Null embedded objects
    // -------------------------------------------------------------------------

    @Test
    void ensureSegmentCannotBeNull() {
        // Arrange + Act + Assert
        assertThrows(IllegalArgumentException.class,
                () -> new WindRecord(ACA_CODE, SOURCE,
                        null, validAltitudeSlot(), validWind(), validTimeWindow()));
    }

    @Test
    void ensureAltitudeSlotCannotBeNull() {
        // Arrange + Act + Assert
        assertThrows(IllegalArgumentException.class,
                () -> new WindRecord(ACA_CODE, SOURCE,
                        validSegment(), null, validWind(), validTimeWindow()));
    }

    @Test
    void ensureWindVectorCannotBeNull() {
        // Arrange + Act + Assert
        assertThrows(IllegalArgumentException.class,
                () -> new WindRecord(ACA_CODE, SOURCE,
                        validSegment(), validAltitudeSlot(), null, validTimeWindow()));
    }

    @Test
    void ensureTimeWindowCannotBeNull() {
        // Arrange + Act + Assert
        assertThrows(IllegalArgumentException.class,
                () -> new WindRecord(ACA_CODE, SOURCE,
                        validSegment(), validAltitudeSlot(), validWind(), null));
    }

    // -------------------------------------------------------------------------
    // identity() — id is null before persistence, but identity() should not throw
    // -------------------------------------------------------------------------

    @Test
    void ensureIdentityIsNullBeforePersistence() {
        // Arrange
        final WindRecord record = new WindRecord(
                ACA_CODE, SOURCE,
                validSegment(), validAltitudeSlot(), validWind(), validTimeWindow());

        // Act + Assert — no exception, id is null until JPA assigns it
        assertNull(record.identity());
    }

    // -------------------------------------------------------------------------
    // sameAs
    // -------------------------------------------------------------------------

    @Test
    void ensureSameRecordIsDetectedAsSameAs() {
        // Arrange
        final WindRecord a = new WindRecord(
                ACA_CODE, SOURCE,
                validSegment(), validAltitudeSlot(), validWind(), validTimeWindow());
        final WindRecord b = new WindRecord(
                ACA_CODE, SOURCE,
                validSegment(), validAltitudeSlot(), validWind(), validTimeWindow());

        // Assert
        assertTrue(a.sameAs(b));
    }

    @Test
    void ensureDifferentSourceProducesDifferentRecord() {
        // Arrange
        final WindRecord a = new WindRecord(
                ACA_CODE, "CW_WeatherData_v0",
                validSegment(), validAltitudeSlot(), validWind(), validTimeWindow());
        final WindRecord b = new WindRecord(
                ACA_CODE, "HP_WeatherData_v0",
                validSegment(), validAltitudeSlot(), validWind(), validTimeWindow());

        // Assert
        assertFalse(a.sameAs(b));
    }
}
