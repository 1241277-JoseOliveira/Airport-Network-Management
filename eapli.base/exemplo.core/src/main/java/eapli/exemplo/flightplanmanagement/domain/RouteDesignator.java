package eapli.exemplo.flightplanmanagement.domain;

import eapli.framework.domain.model.ValueObject;
import eapli.framework.validations.Preconditions;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Value Object para representar o designador de rota.
 * Regra: 2 letras seguidas de até 4 números.
 */
@Embeddable
public class RouteDesignator implements ValueObject {

    private static final Pattern ROUTE_PATTERN = Pattern.compile("^[A-Za-z]{2}\\d{1,4}$");

    @Column(name = "route_designator", nullable = true)
    private String route;

    protected RouteDesignator() {
        // Para o ORM
    }

    public RouteDesignator(final String route) {
        Preconditions.nonNull(route, "A rota não pode ser nula.");
        Preconditions.ensure(ROUTE_PATTERN.matcher(route).matches(), 
            "Formato de rota inválido. Deve ter 2 letras seguidas de até 4 números (ex: TP12).");
        this.route = route;
    }

    public String route() {
        return route;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        RouteDesignator that = (RouteDesignator) o;
        return Objects.equals(route, that.route);
    }

    @Override
    public int hashCode() {
        return Objects.hash(route);
    }

    @Override
    public String toString() {
        return route;
    }
}
