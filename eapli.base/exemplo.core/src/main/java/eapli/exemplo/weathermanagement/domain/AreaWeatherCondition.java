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

    @Override
    public String toString() {
        return String.format("Wind: %.1fm/s @ %.1fº | Visibility: %.1fkm | Precip: %s (%.1fmm/h) | Temp: %.1fºC",
                wind.speedMs(), wind.directionDeg(),
                visibility.distanceKm(),
                precipitation.type(), precipitation.intensityMmPerHour(),
                temperature.valueCelsius());
    }
}
