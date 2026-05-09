package eapli.exemplo.flightplanmanagement.domain;

import eapli.framework.domain.model.ValueObject;
import eapli.framework.validations.Preconditions;
import jakarta.persistence.Embeddable;
import java.util.Objects;

/**
 * Value Object que identifica univocamente um voo.
 * Formato: iniciais da companhia aérea (2-3 letras) seguidas de até 4 dígitos.
 * Exemplos válidos: TAP1234, TP501, BA25.
 */
@Embeddable
public class FlightDesignator implements ValueObject {

    private String designator;

    protected FlightDesignator() {
        // Construtor protegido para ORM (JPA/Hibernate)
    }

    public FlightDesignator(final String designator) {
        Preconditions.nonNull(designator, "O designador de voo não pode ser nulo.");
        Preconditions.ensure(designator.matches("[A-Za-z]{2,3}[0-9]{1,4}"),
                "O designador de voo deve ter 2-3 letras seguidas de 1-4 dígitos (ex: TAP1234).");
        this.designator = designator.toUpperCase();
    }

    public String value() {
        return designator;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        FlightDesignator other = (FlightDesignator) o;
        return Objects.equals(designator, other.designator);
    }

    @Override
    public int hashCode() {
        return Objects.hash(designator);
    }

    @Override
    public String toString() {
        return designator;
    }
}
