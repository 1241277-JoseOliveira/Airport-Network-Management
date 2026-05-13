package eapli.exemplo.airportmanagement.domain;

import eapli.framework.domain.model.ValueObject;
import eapli.framework.validations.Preconditions;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.util.Objects;

/**
 * Value Object that represents the elevation of an Airport in meters above sea level.
 */
@Embeddable
public class Elevation implements ValueObject {

    @Column(name = "elevation_meters", nullable = false)
    private double meters;

    protected Elevation() {
        // for ORM only
    }

    public Elevation(double meters) {
        // According to real-world data, the lowest exposed land is the Dead Sea shore at around -430m.
        // We'll set a safe boundary for realistic airports.
        Preconditions.ensure(meters >= -500 && meters <= 9000, "A elevação deve estar entre -500 e 9000 metros acima do nível do mar.");
        this.meters = meters;
    }

    public double meters() {
        return meters;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Elevation other = (Elevation) o;
        return Double.compare(other.meters, meters) == 0;
    }

    @Override
    public int hashCode() {
        return Objects.hash(meters);
    }

    @Override
    public String toString() {
        return String.format("%f m", meters);
    }
}
