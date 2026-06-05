package eapli.exemplo.flightplanmanagement.domain;

import eapli.framework.domain.model.ValueObject;
import eapli.framework.validations.Preconditions;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.util.Objects;

/**
 * Value Object que representa a velocidade numa fase de voo.
 * O valor é expresso em nós (knots) e deve ser estritamente positivo.
 */
@Embeddable
public class PhaseSpeed implements ValueObject {

    @Column(name = "speed_knots")
    private double speedKnots;

    protected PhaseSpeed() {
        // Construtor protegido para ORM (JPA/Hibernate)
    }

    public PhaseSpeed(final double speedKnots) {
        Preconditions.ensure(speedKnots > 0, "A velocidade da fase deve ser estritamente positiva (em knots).");
        this.speedKnots = speedKnots;
    }

    public double speedKnots() {
        return speedKnots;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        PhaseSpeed other = (PhaseSpeed) o;
        return Double.compare(other.speedKnots, speedKnots) == 0;
    }

    @Override
    public int hashCode() {
        return Objects.hash(speedKnots);
    }

    @Override
    public String toString() {
        return String.format("%.1f kt", speedKnots);
    }
}
