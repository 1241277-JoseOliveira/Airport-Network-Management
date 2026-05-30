package eapli.exemplo.weathermanagement.domain;

import eapli.framework.domain.model.ValueObject;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Value Object representing a temporal window on a given date.
 *
 * <p>Invariants:
 * <ul>
 *   <li>{@code date}, {@code start}, and {@code end} must not be null.</li>
 *   <li>{@code end} must be strictly after {@code start}.</li>
 * </ul>
 */
@Embeddable
public class TimeWindow implements ValueObject {

    @Column(name = "ref_date", nullable = false)
    private LocalDate date;

    @Column(name = "time_start", nullable = false)
    private LocalTime start;

    @Column(name = "time_end", nullable = false)
    private LocalTime end;

    /** For JPA. */
    protected TimeWindow() {
    }

    /**
     * Creates a new TimeWindow.
     *
     * @param date  the reference date; must not be null
     * @param start the start time; must not be null
     * @param end   the end time; must be strictly after {@code start}
     */
    public TimeWindow(final LocalDate date, final LocalTime start, final LocalTime end) {
        if (date == null) {
            throw new IllegalArgumentException("date must not be null.");
        }
        if (start == null) {
            throw new IllegalArgumentException("start must not be null.");
        }
        if (end == null) {
            throw new IllegalArgumentException("end must not be null.");
        }
        if (!end.isAfter(start)) {
            throw new IllegalArgumentException(
                    "end must be after start. start=" + start + ", end=" + end);
        }
        this.date = date;
        this.start = start;
        this.end = end;
    }

    public LocalDate date() {
        return date;
    }

    public LocalTime start() {
        return start;
    }

    public LocalTime end() {
        return end;
    }

    @Override
    public boolean equals(final Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof TimeWindow)) return false;
        final TimeWindow other = (TimeWindow) obj;
        return date.equals(other.date)
                && start.equals(other.start)
                && end.equals(other.end);
    }

    @Override
    public int hashCode() {
        return java.util.Objects.hash(date, start, end);
    }

    @Override
    public String toString() {
        return "TimeWindow{date=" + date + ", start=" + start + ", end=" + end + "}";
    }
}
