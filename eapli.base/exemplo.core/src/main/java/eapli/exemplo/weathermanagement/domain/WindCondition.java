package eapli.exemplo.weathermanagement.domain;

import eapli.framework.domain.model.ValueObject;
import jakarta.persistence.Embeddable;

@Embeddable
public class WindCondition implements ValueObject {

    private double speedMs;
    private double directionDeg;

    protected WindCondition() {
    }

    public WindCondition(final double speedMs, final double directionDeg) {
        if (speedMs < 0) {
            throw new IllegalArgumentException("A velocidade do vento não pode ser negativa.");
        }
        if (directionDeg < 0 || directionDeg > 360) {
            throw new IllegalArgumentException("A direção do vento deve estar entre 0 e 360 graus.");
        }
        this.speedMs = speedMs;
        this.directionDeg = directionDeg;
    }

    public double speedMs() {
        return speedMs;
    }

    public double directionDeg() {
        return directionDeg;
    }
}
