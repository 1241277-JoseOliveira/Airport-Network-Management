package eapli.exemplo.weathermanagement.domain;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link TimeWindow}.
 */
class TimeWindowTest {

    private static final LocalDate DATE  = LocalDate.of(2026, 6, 22);
    private static final LocalTime START = LocalTime.of(5, 0);
    private static final LocalTime END   = LocalTime.of(7, 30);

    // -------------------------------------------------------------------------
    // Valid creation
    // -------------------------------------------------------------------------

    @Test
    void ensureValidTimeWindow() {
        // Arrange + Act
        final TimeWindow tw = new TimeWindow(DATE, START, END);

        // Assert
        assertEquals(DATE,  tw.date());
        assertEquals(START, tw.start());
        assertEquals(END,   tw.end());
    }

    // -------------------------------------------------------------------------
    // Validation failures
    // -------------------------------------------------------------------------

    @Test
    void ensureNullDateIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> new TimeWindow(null, START, END));
    }

    @Test
    void ensureNullStartIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> new TimeWindow(DATE, null, END));
    }

    @Test
    void ensureNullEndIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> new TimeWindow(DATE, START, null));
    }

    @Test
    void ensureEndBeforeStartIsRejected() {
        // Arrange + Act + Assert
        assertThrows(IllegalArgumentException.class,
                () -> new TimeWindow(DATE, END, START));
    }

    @Test
    void ensureEndEqualToStartIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> new TimeWindow(DATE, START, START));
    }

    // -------------------------------------------------------------------------
    // equals / hashCode
    // -------------------------------------------------------------------------

    @Test
    void ensureEqualWindowsAreEqual() {
        // Arrange
        final TimeWindow a = new TimeWindow(DATE, START, END);
        final TimeWindow b = new TimeWindow(DATE, START, END);

        // Assert
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    void ensureDifferentWindowsAreNotEqual() {
        // Arrange
        final TimeWindow a = new TimeWindow(DATE, START, END);
        final TimeWindow b = new TimeWindow(DATE, START, LocalTime.of(8, 0));

        // Assert
        assertNotEquals(a, b);
    }
}
