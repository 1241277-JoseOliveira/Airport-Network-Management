package eapli.exemplo.airportmanagement.domain;

import eapli.framework.domain.model.ValueObject;
import eapli.framework.validations.Preconditions;
import jakarta.persistence.Embeddable;
import java.util.Objects;

@Embeddable
public class IataCode implements ValueObject, Comparable<IataCode> {
    private String iataCode;

    protected IataCode() {
        // for ORM only
    }

    public IataCode(final String iataCode) {
        Preconditions.nonNull(iataCode, "O código IATA não pode ser nulo.");
        Preconditions.ensure(iataCode.matches("[A-Za-z]{3,4}"), "O código IATA/ICAO deve ter 3 ou 4 letras.");
        this.iataCode = iataCode.toUpperCase();
    }

    @Override
    public int compareTo(IataCode o) {
        return this.iataCode.compareTo(o.iataCode);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        IataCode other = (IataCode) o;
        return Objects.equals(iataCode, other.iataCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(iataCode);
    }

    @Override
    public String toString() {
        return this.iataCode;
    }
}