package eapli.exemplo.aircraftmanagement.domain;

import eapli.framework.domain.model.ValueObject;
import eapli.framework.validations.Preconditions;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.util.Objects;

@Embeddable
public class EmptyWeight implements ValueObject, Comparable<EmptyWeight> {

    @Column(name = "emptyWeight")
    private double value;

    protected EmptyWeight() {
        // for ORM
    }

    public EmptyWeight(final double value) {
        Preconditions.ensure(value > 0, "Empty weight must be greater than zero.");
        this.value = value;
    }

    public double value() {
        return this.value;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        final EmptyWeight that = (EmptyWeight) o;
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
    public int compareTo(final EmptyWeight o) {
        return Double.compare(this.value, o.value);
    }
}
