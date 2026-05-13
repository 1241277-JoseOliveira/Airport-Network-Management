package eapli.exemplo.aircraftmanagement.domain;

import eapli.framework.domain.model.ValueObject;
import eapli.framework.validations.Preconditions;
import jakarta.persistence.Embeddable;

import java.util.Objects;

@Embeddable
public class Power implements ValueObject {

    private double powerValue;

    protected Power() {
        // for ORM
    }

    public Power(double powerValue) {
        Preconditions.ensure(powerValue > 0, "Power must be greater than zero.");
        this.powerValue = powerValue;
    }

    public double value() {
        return this.powerValue;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Power power = (Power) o;
        return Double.compare(power.powerValue, powerValue) == 0;
    }

    @Override
    public int hashCode() {
        return Objects.hash(powerValue);
    }

    @Override
    public String toString() {
        return String.valueOf(powerValue);
    }
}
