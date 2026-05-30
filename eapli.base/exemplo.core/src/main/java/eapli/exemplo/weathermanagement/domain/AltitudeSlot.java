package eapli.exemplo.weathermanagement.domain;

import eapli.framework.domain.model.ValueObject;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

/**
 * Value Object representing an altitude band defined by a minimum and maximum
 * altitude in feet.
 *
 * <p>Invariants:
 * <ul>
 *   <li>{@code minFeet} must be >= 0.</li>
 *   <li>{@code maxFeet} must be strictly greater than {@code minFeet}.</li>
 * </ul>
 */
@Embeddable
public class AltitudeSlot implements ValueObject {

    @Column(name = "min_feet", nullable = false)
    private int minFeet;

    @Column(name = "max_feet", nullable = false)
    private int maxFeet;

    /** For JPA. */
    protected AltitudeSlot() {
    }

    /**
     * Creates a new AltitudeSlot.
     *
     * @param minFeet lower altitude bound in feet (>= 0)
     * @param maxFeet upper altitude bound in feet (> minFeet)
     */
    public AltitudeSlot(final int minFeet, final int maxFeet) {
        if (minFeet < 0) {
            throw new IllegalArgumentException(
                    "minFeet must be >= 0, got: " + minFeet);
        }
        if (maxFeet <= minFeet) {
            throw new IllegalArgumentException(
                    "maxFeet must be > minFeet. minFeet=" + minFeet + ", maxFeet=" + maxFeet);
        }
        this.minFeet = minFeet;
        this.maxFeet = maxFeet;
    }

    public int minFeet() {
        return minFeet;
    }

    public int maxFeet() {
        return maxFeet;
    }

    @Override
    public boolean equals(final Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof AltitudeSlot)) return false;
        final AltitudeSlot other = (AltitudeSlot) obj;
        return minFeet == other.minFeet && maxFeet == other.maxFeet;
    }

    @Override
    public int hashCode() {
        return java.util.Objects.hash(minFeet, maxFeet);
    }

    @Override
    public String toString() {
        return "AltitudeSlot{minFeet=" + minFeet + ", maxFeet=" + maxFeet + "}";
    }
}
