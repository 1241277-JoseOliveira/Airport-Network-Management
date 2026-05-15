package eapli.exemplo.weathermanagement.domain;

import eapli.framework.domain.model.ValueObject;
import jakarta.persistence.Embeddable;

@Embeddable
public class Visibility implements ValueObject {

    private double distanceKm;

    protected Visibility() {
    }

    public Visibility(final double distanceKm) {
        if (distanceKm < 0) {
            throw new IllegalArgumentException("A visibilidade não pode ser negativa.");
        }
        this.distanceKm = distanceKm;
    }

    public double distanceKm() {
        return distanceKm;
    }
}
