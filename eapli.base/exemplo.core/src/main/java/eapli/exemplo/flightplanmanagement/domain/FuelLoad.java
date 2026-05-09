package eapli.exemplo.flightplanmanagement.domain;

import eapli.framework.domain.model.ValueObject;
import eapli.framework.validations.Preconditions;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.util.Objects;

/**
 * Value Object que representa a carga de combustível de um FlightLeg.
 * O valor é expresso em quilogramas (kg) e deve ser estritamente positivo.
 */
@Embeddable
public class FuelLoad implements ValueObject {

    @Column(name = "fuel_kg")
    private double amountKg;

    protected FuelLoad() {
        // Construtor protegido para ORM (JPA/Hibernate)
    }

    public FuelLoad(final double amountKg) {
        Preconditions.ensure(amountKg > 0, "A carga de combustível deve ser superior a 0 kg.");
        this.amountKg = amountKg;
    }

    public double amountKg() {
        return amountKg;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        FuelLoad other = (FuelLoad) o;
        return Double.compare(other.amountKg, amountKg) == 0;
    }

    @Override
    public int hashCode() {
        return Objects.hash(amountKg);
    }

    @Override
    public String toString() {
        return String.format("%.1f kg", amountKg);
    }
}
