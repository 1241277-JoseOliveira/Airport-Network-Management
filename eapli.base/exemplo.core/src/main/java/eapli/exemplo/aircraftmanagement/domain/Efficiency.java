package eapli.exemplo.aircraftmanagement.domain;

import eapli.framework.domain.model.ValueObject;
import eapli.framework.validations.Preconditions;
import jakarta.persistence.Embeddable;

import java.util.Objects;

@Embeddable
public class Efficiency implements ValueObject {

    private double efficiencyValue;

    protected Efficiency() {
        // for ORM
    }

    public Efficiency(double efficiencyValue) {
        Preconditions.ensure(efficiencyValue > 0, "Efficiency must be greater than zero.");
        this.efficiencyValue = efficiencyValue;
    }

    public double value() {
        return this.efficiencyValue;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Efficiency that = (Efficiency) o;
        return Double.compare(that.efficiencyValue, efficiencyValue) == 0;
    }

    @Override
    public int hashCode() {
        return Objects.hash(efficiencyValue);
    }

    @Override
    public String toString() {
        return String.valueOf(efficiencyValue);
    }
}
