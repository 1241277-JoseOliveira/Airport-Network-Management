package eapli.exemplo.aircraftmanagement.domain;

import eapli.framework.domain.model.ValueObject;
import eapli.framework.validations.Preconditions;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.util.Objects;

@Embeddable
public class MaxTakeOffWeight implements ValueObject, Comparable<MaxTakeOffWeight> {

    @Column(name = "maxTakeOffWeight")
    private double value;

    protected MaxTakeOffWeight() {
        // for ORM
    }

    public MaxTakeOffWeight(final double value) {
        Preconditions.ensure(value > 0, "Maximum take-off weight must be greater than zero.");
        this.value = value;
    }

    public double value() {
        return this.value;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        final MaxTakeOffWeight that = (MaxTakeOffWeight) o;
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
    public int compareTo(final MaxTakeOffWeight o) {
        return Double.compare(this.value, o.value);
    }
}
