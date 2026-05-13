package eapli.exemplo.aircontrolarea.domain;

import eapli.framework.domain.model.ValueObject;
import eapli.framework.validations.Preconditions;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.util.Objects;

/**
 * Value Object que representa a reserva mínima de combustível (em litros)
 * exigida numa Air Control Area.
 */
@Embeddable
public class FuelCapacity implements ValueObject {

    @Column(name = "min_fuel_reserve_litres", nullable = false)
    private double valueLitres;

    protected FuelCapacity() {
        // for ORM only
    }

    public FuelCapacity(final double valueLitres) {
        Preconditions.ensure(valueLitres > 0,
                "A capacidade de combustível deve ser superior a 0 litros.");
        this.valueLitres = valueLitres;
    }

    public double valueLitres() {
        return valueLitres;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        final FuelCapacity other = (FuelCapacity) o;
        return Double.compare(other.valueLitres, valueLitres) == 0;
    }

    @Override
    public int hashCode() {
        return Objects.hash(valueLitres);
    }

    @Override
    public String toString() {
        return valueLitres + " L";
    }
}
