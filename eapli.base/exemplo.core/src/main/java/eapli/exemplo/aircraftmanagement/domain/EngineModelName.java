package eapli.exemplo.aircraftmanagement.domain;

import eapli.framework.domain.model.ValueObject;
import eapli.framework.validations.Preconditions;
import jakarta.persistence.Embeddable;

import java.util.Objects;

@Embeddable
public class EngineModelName implements ValueObject, Comparable<EngineModelName> {

    private String name;

    protected EngineModelName() {
        // for ORM
    }

    public EngineModelName(String name) {
        Preconditions.ensure(name != null && !name.trim().isEmpty(), "Engine model name cannot be null or empty.");
        this.name = name;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        EngineModelName that = (EngineModelName) o;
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
    public int compareTo(EngineModelName o) {
        return this.name.compareTo(o.name);
    }
}
