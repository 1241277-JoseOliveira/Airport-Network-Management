package eapli.exemplo.aircontrolarea.domain;

import eapli.framework.domain.model.ValueObject;
import eapli.framework.validations.Preconditions;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.util.Objects;

/**
 * Value Object que representa o código único de uma Air Control Area.
 * Formato esperado: 3 letras maiúsculas seguidas de 2 dígitos (ex: EUR01, NAM03).
 */
@Embeddable
public class AreaCode implements ValueObject, Comparable<AreaCode> {

    @Column(nullable = false)
    private String code;

    protected AreaCode() {
        // for ORM only
    }

    public AreaCode(final String code) {
        Preconditions.nonNull(code, "O código da área não pode ser nulo.");
        Preconditions.nonEmpty(code, "O código da área não pode ser vazio.");
        Preconditions.ensure(code.matches("[A-Z]{3}\\d{2}"),
                "O código da área deve ter 3 letras maiúsculas seguidas de 2 dígitos (ex: EUR01).");
        this.code = code;
    }

    public String code() {return code;}

    @Override
    public int compareTo(final AreaCode other) {
        return this.code.compareTo(other.code);
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        final AreaCode other = (AreaCode) o;
        return Objects.equals(code, other.code);
    }

    @Override
    public int hashCode() {
        return Objects.hash(code);
    }

    @Override
    public String toString() {
        return this.code;
    }
}
