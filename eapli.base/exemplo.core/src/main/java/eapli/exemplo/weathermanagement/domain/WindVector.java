package eapli.exemplo.weathermanagement.domain;

import eapli.framework.domain.model.ValueObject;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

/**
 * Value Object representing the wind direction and speed at a given point.
 *
 * <p>Speed is stored in knots and exposed both as knots and as m/s via
 * {@link #speedMs()} using the conversion factor 1 knot = 0.514444 m/s.
 *
 * <p>Invariants:
 * <ul>
 *   <li>{@code directionDeg} must be in [0, 360].</li>
 *   <li>{@code speedKnots} must be >= 0.</li>
 * </ul>
 */
@Embeddable
public class WindVector implements ValueObject {

    private static final double KNOTS_TO_MS = 0.514444;

    @Column(name = "direction_deg", nullable = false)
    private double directionDeg;

    @Column(name = "speed_knots", nullable = false)
    private double speedKnots;

    /** For JPA. */
    protected WindVector() {
    }

    /**
     * Creates a new WindVector.
     *
     * @param directionDeg wind direction in degrees [0, 360]
     * @param speedKnots   wind speed in knots (>= 0)
     */
    public WindVector(final double directionDeg, final double speedKnots) {
        if (directionDeg < 0 || directionDeg > 360) {
            throw new IllegalArgumentException(
                    "directionDeg must be in [0, 360], got: " + directionDeg);
        }
        if (speedKnots < 0) {
            throw new IllegalArgumentException(
                    "speedKnots must be >= 0, got: " + speedKnots);
        }
        this.directionDeg = directionDeg;
        this.speedKnots = speedKnots;
    }

    public double directionDeg() {
        return directionDeg;
    }

    public double speedKnots() {
        return speedKnots;
    }

    /**
     * Returns the wind speed converted to metres per second.
     *
     * @return speed in m/s
     */
    public double speedMs() {
        return speedKnots * KNOTS_TO_MS;
    }

    @Override
    public boolean equals(final Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof WindVector)) return false;
        final WindVector other = (WindVector) obj;
        return Double.compare(directionDeg, other.directionDeg) == 0
                && Double.compare(speedKnots, other.speedKnots) == 0;
    }

    @Override
    public int hashCode() {
        return java.util.Objects.hash(directionDeg, speedKnots);
    }

    @Override
    public String toString() {
        return "WindVector{directionDeg=" + directionDeg
                + ", speedKnots=" + speedKnots
                + ", speedMs=" + speedMs() + "}";
    }
}
