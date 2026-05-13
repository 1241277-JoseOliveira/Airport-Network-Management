package eapli.exemplo.aircraftmanagement.domain;

import eapli.framework.domain.model.ValueObject;
import eapli.framework.validations.Preconditions;
import jakarta.persistence.Embeddable;

import java.util.Objects;

@Embeddable
public class Manufacturer implements ValueObject, Comparable<Manufacturer> {

    private String manufacturerName;

    protected Manufacturer() {
        // for ORM
    }

    public Manufacturer(String manufacturerName) {
        Preconditions.ensure(manufacturerName != null && !manufacturerName.trim().isEmpty(), "Manufacturer name cannot be null or empty.");
        this.manufacturerName = manufacturerName;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Manufacturer that = (Manufacturer) o;
        return Objects.equals(manufacturerName, that.manufacturerName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(manufacturerName);
    }

    @Override
    public String toString() {
        return this.manufacturerName;
    }

    @Override
    public int compareTo(Manufacturer o) {
        return this.manufacturerName.compareTo(o.manufacturerName);
    }
}
