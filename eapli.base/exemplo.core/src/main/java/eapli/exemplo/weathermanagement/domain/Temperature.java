package eapli.exemplo.weathermanagement.domain;

import eapli.framework.domain.model.ValueObject;
import jakarta.persistence.Embeddable;

@Embeddable
public class Temperature implements ValueObject {

    private double valueCelsius;

    protected Temperature() {
    }

    public Temperature(final double valueCelsius) {
        if (valueCelsius < -100 || valueCelsius > 60) {
            throw new IllegalArgumentException("A temperatura deve estar num intervalo fisicamente plausível (-100 a 60 °C).");
        }
        this.valueCelsius = valueCelsius;
    }

    public double valueCelsius() {
        return valueCelsius;
    }
}
