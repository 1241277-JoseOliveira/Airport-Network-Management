package eapli.exemplo.airportmanagement.domain;

import eapli.framework.domain.model.ValueObject;
import eapli.framework.validations.Preconditions;
import jakarta.persistence.Embeddable;
import java.util.Objects;

@Embeddable
public class CountryCode implements ValueObject {
    private String code;

    protected CountryCode() {
        // for ORM only
    }

    public CountryCode(final String code) {
        Preconditions.nonNull(code, "O código do país não pode ser nulo.");
        Preconditions.ensure(code.matches("[A-Za-z]{2}"), "O código do país deve ter exatamente 2 letras (ISO 3166-1 alpha-2).");
        this.code = code.toUpperCase();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CountryCode other = (CountryCode) o;
        return Objects.equals(code, other.code);
    }

    @Override
    public int hashCode() {
        return Objects.hash(code);
    }

    @Override
    public String toString() {
        return code;
    }
}