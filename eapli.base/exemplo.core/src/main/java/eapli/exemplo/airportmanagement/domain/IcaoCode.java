package eapli.exemplo.airportmanagement.domain;

import eapli.framework.domain.model.ValueObject;
import eapli.framework.validations.Preconditions;
import jakarta.persistence.Embeddable;
import java.util.Objects;

@Embeddable
public class IcaoCode implements ValueObject {
    private String icaoCode;

    protected IcaoCode() {
        // for ORM only
    }

    public IcaoCode(final String icaoCode) {
        Preconditions.nonNull(icaoCode, "O código ICAO não pode ser nulo.");
        Preconditions.ensure(icaoCode.matches("[A-Za-z]{4}"), "O código ICAO deve ter exatamente 4 letras.");
        this.icaoCode = icaoCode.toUpperCase();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        IcaoCode other = (IcaoCode) o;
        return Objects.equals(icaoCode, other.icaoCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(icaoCode);
    }

    @Override
    public String toString() {
        return this.icaoCode;
    }
}