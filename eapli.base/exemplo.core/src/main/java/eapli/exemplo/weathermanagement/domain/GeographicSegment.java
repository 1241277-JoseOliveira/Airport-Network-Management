package eapli.exemplo.weathermanagement.domain;

import eapli.framework.domain.model.ValueObject;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

/**
 * Value Object representing a geographic segment defined by two geographic
 * coordinates (start and end).
 *
 * <p>Invariants:
 * <ul>
 *   <li>Latitude values must be in [-90, 90].</li>
 *   <li>Longitude values must be in [-180, 180].</li>
 *   <li>Start and end coordinates must differ.</li>
 * </ul>
 */
@Embeddable
public class GeographicSegment implements ValueObject {

    @Column(name = "start_lat", nullable = false)
    private double startLat;

    @Column(name = "start_lon", nullable = false)
    private double startLon;

    @Column(name = "end_lat", nullable = false)
    private double endLat;

    @Column(name = "end_lon", nullable = false)
    private double endLon;

    /** For JPA. */
    protected GeographicSegment() {
    }

    /**
     * Creates a new GeographicSegment.
     *
     * @param startLat start latitude  [-90, 90]
     * @param startLon start longitude [-180, 180]
     * @param endLat   end latitude    [-90, 90]
     * @param endLon   end longitude   [-180, 180]
     */
    public GeographicSegment(final double startLat, final double startLon,
                              final double endLat, final double endLon) {
        if (startLat < -90 || startLat > 90) {
            throw new IllegalArgumentException(
                    "startLat must be in [-90, 90], got: " + startLat);
        }
        if (startLon < -180 || startLon > 180) {
            throw new IllegalArgumentException(
                    "startLon must be in [-180, 180], got: " + startLon);
        }
        if (endLat < -90 || endLat > 90) {
            throw new IllegalArgumentException(
                    "endLat must be in [-90, 90], got: " + endLat);
        }
        if (endLon < -180 || endLon > 180) {
            throw new IllegalArgumentException(
                    "endLon must be in [-180, 180], got: " + endLon);
        }
        if (Double.compare(startLat, endLat) == 0 && Double.compare(startLon, endLon) == 0) {
            throw new IllegalArgumentException(
                    "Start and end coordinates must not be equal.");
        }
        this.startLat = startLat;
        this.startLon = startLon;
        this.endLat = endLat;
        this.endLon = endLon;
    }

    public double startLat() {
        return startLat;
    }

    public double startLon() {
        return startLon;
    }

    public double endLat() {
        return endLat;
    }

    public double endLon() {
        return endLon;
    }

    @Override
    public boolean equals(final Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof GeographicSegment)) return false;
        final GeographicSegment other = (GeographicSegment) obj;
        return Double.compare(startLat, other.startLat) == 0
                && Double.compare(startLon, other.startLon) == 0
                && Double.compare(endLat, other.endLat) == 0
                && Double.compare(endLon, other.endLon) == 0;
    }

    @Override
    public int hashCode() {
        return java.util.Objects.hash(startLat, startLon, endLat, endLon);
    }

    @Override
    public String toString() {
        return "GeographicSegment{"
                + "start=(" + startLat + "," + startLon + ")"
                + ", end=(" + endLat + "," + endLon + ")"
                + "}";
    }
}
