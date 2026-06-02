package eapli.exemplo.aircraftmanagement.domain;

import eapli.framework.domain.model.ValueObject;
import eapli.framework.validations.Preconditions;
import jakarta.persistence.Embeddable;

import java.util.Objects;

@Embeddable
public class AircraftModelName implements ValueObject, Comparable<AircraftModelName> {

    private String name;

    protected AircraftModelName() {
        // for ORM
    }

    public AircraftModelName(final String name) {
        Preconditions.ensure(name != null && !name.trim().isEmpty(), "Aircraft model name cannot be null or empty.");
        this.name = name;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        final AircraftModelName that = (AircraftModelName) o;
        return Objects.equals(name, that.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name);
    }

    @Override
    public String toString() {
        return this.name;
    }

    @Override
    public int compareTo(final AircraftModelName o) {
        return this.name.compareTo(o.name);
    }
}
