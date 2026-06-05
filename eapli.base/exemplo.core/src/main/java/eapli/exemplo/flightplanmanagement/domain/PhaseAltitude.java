package eapli.exemplo.flightplanmanagement.domain;

import eapli.framework.domain.model.ValueObject;
import eapli.framework.validations.Preconditions;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.util.Objects;

/**
 * Value Object que representa a altitude numa fase de voo.
 * O valor é expresso em metros e deve ser maior ou igual a zero (0 = solo).
 */
@Embeddable
public class PhaseAltitude implements ValueObject {

    @Column(name = "altitude_metres")
    private double altitudeMetres;

    protected PhaseAltitude() {
        // Construtor protegido para ORM (JPA/Hibernate)
    }

    public PhaseAltitude(final double altitudeMetres) {
        Preconditions.ensure(altitudeMetres >= 0, "A altitude da fase deve ser maior ou igual a zero metros (0 = solo).");
        this.altitudeMetres = altitudeMetres;
    }

    public double altitudeMetres() {
        return altitudeMetres;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        PhaseAltitude other = (PhaseAltitude) o;
        return Double.compare(other.altitudeMetres, altitudeMetres) == 0;
    }

    @Override
    public int hashCode() {
        return Objects.hash(altitudeMetres);
    }

    @Override
    public String toString() {
        return String.format("%.1f m", altitudeMetres);
    }
}
