package eapli.exemplo.aircraftmanagement.domain;

import eapli.framework.domain.model.ValueObject;
import eapli.framework.validations.Preconditions;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.util.Objects;

@Embeddable
public class MaxPassengerCapacity implements ValueObject, Comparable<MaxPassengerCapacity> {

    @Column(name = "maxPassengerCapacity")
    private int value;

    protected MaxPassengerCapacity() {
        // for ORM
    }

    public MaxPassengerCapacity(final int value) {
        Preconditions.ensure(value >= 0, "Maximum passenger capacity cannot be negative.");
        this.value = value;
    }

    public int value() {
        return this.value;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        final MaxPassengerCapacity that = (MaxPassengerCapacity) o;
        return this.value == that.value;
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
    public int compareTo(final MaxPassengerCapacity o) {
        return Integer.compare(this.value, o.value);
    }
}
