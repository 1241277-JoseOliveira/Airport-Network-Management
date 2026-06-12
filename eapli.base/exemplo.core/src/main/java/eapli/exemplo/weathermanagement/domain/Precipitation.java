package eapli.exemplo.weathermanagement.domain;

import eapli.framework.domain.model.ValueObject;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

@Embeddable
public class Precipitation implements ValueObject {

    @jakarta.persistence.Convert(converter = PrecipitationTypeConverter.class)
    private PrecipitationType type;

    private double intensityMmPerHour;

    protected Precipitation() {
    }

    public Precipitation(final PrecipitationType type, final double intensityMmPerHour) {
        if (type == null) {
            throw new IllegalArgumentException("O tipo de precipitação é obrigatório.");
        }
        if (intensityMmPerHour < 0) {
            throw new IllegalArgumentException("A intensidade de precipitação não pode ser negativa.");
        }
        this.type = type;
        this.intensityMmPerHour = intensityMmPerHour;
    }

    public PrecipitationType type() {
        return type;
    }

    public double intensityMmPerHour() {
        return intensityMmPerHour;
    }
}
