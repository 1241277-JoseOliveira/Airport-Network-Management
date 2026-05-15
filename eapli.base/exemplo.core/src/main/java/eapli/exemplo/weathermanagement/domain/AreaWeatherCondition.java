package eapli.exemplo.weathermanagement.domain;

import eapli.framework.domain.model.ValueObject;
import jakarta.persistence.Embeddable;
import jakarta.persistence.Embedded;

@Embeddable
public class AreaWeatherCondition implements ValueObject {

    @Embedded
    private WindCondition wind;

    @Embedded
    private Visibility visibility;

    @Embedded
    private Precipitation precipitation;

    @Embedded
    private Temperature temperature;

    protected AreaWeatherCondition() {
    }

    public AreaWeatherCondition(final WindCondition wind, final Visibility visibility,
                                final Precipitation precipitation, final Temperature temperature) {
        if (wind == null || visibility == null || precipitation == null || temperature == null) {
            throw new IllegalArgumentException("Todos os componentes da condição meteorológica são obrigatórios.");
        }
        this.wind = wind;
        this.visibility = visibility;
        this.precipitation = precipitation;
        this.temperature = temperature;
    }

    public WindCondition wind() {
        return wind;
    }

    public Visibility visibility() {
        return visibility;
    }

    public Precipitation precipitation() {
        return precipitation;
    }

    public Temperature temperature() {
        return temperature;
    }
}
