package eapli.exemplo.aircraftmanagement.domain;

import eapli.framework.domain.model.ValueObject;
import eapli.framework.validations.Preconditions;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.util.Objects;

@Embeddable
public class LiftCoefficient implements ValueObject, Comparable<LiftCoefficient> {

    @Column(name = "liftCoefficient")
    private double value;

    protected LiftCoefficient() {
        // for ORM
    }

    public LiftCoefficient(final double value) {
        Preconditions.ensure(value >= 0, "Lift coefficient cannot be negative.");
        this.value = value;
    }

    public double value() {
        return this.value;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        final LiftCoefficient that = (LiftCoefficient) o;
        return Double.compare(that.value, value) == 0;
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }

    @Override
    public String toString() {
        return String.valueOf(value);
    }

    @Override
    public int compareTo(final LiftCoefficient o) {
        return Double.compare(this.value, o.value);
    }
}
