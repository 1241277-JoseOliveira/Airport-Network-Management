package eapli.exemplo.flightplanmanagement.domain;

import eapli.framework.domain.model.ValueObject;
import eapli.framework.validations.Preconditions;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.util.Objects;

/**
 * Value Object que representa a condição de vento num FlightSegment.
 * Armazena a direção do vento (em graus, 0-360) e a velocidade (em nós/knots).
 *
 * Conforme o glossário do projeto:
 * "Represents the condition of the wind, it stores its direction and degrees and its speed."
 */
@Embeddable
public class WindCondition implements ValueObject {

    @Column(name = "wind_direction_degrees")
    private int directionDegrees;

    @Column(name = "wind_speed_knots")
    private double speedKnots;

    protected WindCondition() {
        // Construtor protegido para ORM (JPA/Hibernate)
    }

    public WindCondition(final int directionDegrees, final double speedKnots) {
        Preconditions.ensure(directionDegrees >= 0 && directionDegrees <= 360,
                "A direção do vento deve estar entre 0 e 360 graus.");
        Preconditions.ensure(speedKnots >= 0,
                "A velocidade do vento não pode ser negativa.");
        this.directionDegrees = directionDegrees;
        this.speedKnots = speedKnots;
    }

    public int directionDegrees() {
        return directionDegrees;
    }

    public double speedKnots() {
        return speedKnots;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        WindCondition other = (WindCondition) o;
        return directionDegrees == other.directionDegrees
                && Double.compare(other.speedKnots, speedKnots) == 0;
    }

    @Override
    public int hashCode() {
        return Objects.hash(directionDegrees, speedKnots);
    }

    @Override
    public String toString() {
        return directionDegrees + "° @ " + speedKnots + " kt";
    }
}
