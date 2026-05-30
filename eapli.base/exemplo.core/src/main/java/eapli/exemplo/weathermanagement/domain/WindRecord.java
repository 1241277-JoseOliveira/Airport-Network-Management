package eapli.exemplo.weathermanagement.domain;

import eapli.framework.domain.model.AggregateRoot;
import jakarta.persistence.*;

/**
 * Aggregate Root representing a wind measurement applied to a geographic
 * segment within an altitude band and a temporal window.
 *
 * <p>WindRecord is distinct from WeatherData: WeatherData captures general
 * atmospheric conditions per area/day, while WindRecord captures precise
 * wind vectors over a geographic segment from an identified external source.
 *
 * <p>The combination of (acaCode, source, segment, altitudeSlot, timeWindow)
 * is unique — enforced both at the domain level (via
 * {@link eapli.exemplo.weathermanagement.repositories.WindRecordRepository#existsByKey})
 * and at the database level via the {@code @UniqueConstraint}.
 */
@Entity
@Table(name = "WIND_RECORD",
        uniqueConstraints = @UniqueConstraint(columnNames = {
                "aca_code", "source",
                "start_lat", "start_lon", "end_lat", "end_lon",
                "min_feet", "max_feet",
                "ref_date", "time_start", "time_end"
        }))
public class WindRecord implements AggregateRoot<Long> {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    /** ACA code as it appears in the CSV (e.g. "121"). No FK to AirControlArea. */
    @Column(name = "aca_code", nullable = false)
    private String acaCode;

    /**
     * Identifies the data source — file name without extension and path
     * (e.g. "CW_WeatherData_v0"). Differentiates records from different
     * providers that cover the same segment.
     */
    @Column(name = "source", nullable = false)
    private String source;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "startLat", column = @Column(name = "start_lat", nullable = false)),
            @AttributeOverride(name = "startLon", column = @Column(name = "start_lon", nullable = false)),
            @AttributeOverride(name = "endLat",   column = @Column(name = "end_lat",   nullable = false)),
            @AttributeOverride(name = "endLon",   column = @Column(name = "end_lon",   nullable = false))
    })
    private GeographicSegment segment;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "minFeet", column = @Column(name = "min_feet", nullable = false)),
            @AttributeOverride(name = "maxFeet", column = @Column(name = "max_feet", nullable = false))
    })
    private AltitudeSlot altitudeSlot;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "directionDeg", column = @Column(name = "direction_deg", nullable = false)),
            @AttributeOverride(name = "speedKnots",   column = @Column(name = "speed_knots",   nullable = false))
    })
    private WindVector wind;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "date",  column = @Column(name = "ref_date",   nullable = false)),
            @AttributeOverride(name = "start", column = @Column(name = "time_start", nullable = false)),
            @AttributeOverride(name = "end",   column = @Column(name = "time_end",   nullable = false))
    })
    private TimeWindow timeWindow;

    /** For JPA. */
    protected WindRecord() {
    }

    /**
     * Creates a fully-specified WindRecord.
     *
     * @param acaCode     ACA code string from the CSV; must not be null or blank
     * @param source      source file name without extension; must not be null or blank
     * @param segment     geographic segment; must not be null
     * @param altitudeSlot altitude band; must not be null
     * @param wind        wind vector; must not be null
     * @param timeWindow  temporal window; must not be null
     */
    public WindRecord(final String acaCode,
                      final String source,
                      final GeographicSegment segment,
                      final AltitudeSlot altitudeSlot,
                      final WindVector wind,
                      final TimeWindow timeWindow) {
        if (acaCode == null || acaCode.isBlank()) {
            throw new IllegalArgumentException("acaCode must not be null or blank.");
        }
        if (source == null || source.isBlank()) {
            throw new IllegalArgumentException("source must not be null or blank.");
        }
        if (segment == null) {
            throw new IllegalArgumentException("segment must not be null.");
        }
        if (altitudeSlot == null) {
            throw new IllegalArgumentException("altitudeSlot must not be null.");
        }
        if (wind == null) {
            throw new IllegalArgumentException("wind must not be null.");
        }
        if (timeWindow == null) {
            throw new IllegalArgumentException("timeWindow must not be null.");
        }
        this.acaCode = acaCode.trim();
        this.source = source.trim();
        this.segment = segment;
        this.altitudeSlot = altitudeSlot;
        this.wind = wind;
        this.timeWindow = timeWindow;
    }

    // -------------------------------------------------------------------------
    // accessors
    // -------------------------------------------------------------------------

    public String acaCode() {
        return acaCode;
    }

    public String source() {
        return source;
    }

    public GeographicSegment segment() {
        return segment;
    }

    public AltitudeSlot altitudeSlot() {
        return altitudeSlot;
    }

    public WindVector wind() {
        return wind;
    }

    public TimeWindow timeWindow() {
        return timeWindow;
    }

    // -------------------------------------------------------------------------
    // AggregateRoot contract
    // -------------------------------------------------------------------------

    @Override
    public Long identity() {
        return id;
    }

    @Override
    public boolean sameAs(final Object other) {
        if (!(other instanceof WindRecord)) {
            return false;
        }
        final WindRecord that = (WindRecord) other;
        return this.acaCode.equals(that.acaCode)
                && this.source.equals(that.source)
                && this.segment.equals(that.segment)
                && this.altitudeSlot.equals(that.altitudeSlot)
                && this.timeWindow.equals(that.timeWindow);
    }

    @Override
    public String toString() {
        return "WindRecord{id=" + id
                + ", acaCode='" + acaCode + '\''
                + ", source='" + source + '\''
                + ", segment=" + segment
                + ", altitudeSlot=" + altitudeSlot
                + ", wind=" + wind
                + ", timeWindow=" + timeWindow
                + "}";
    }
}
