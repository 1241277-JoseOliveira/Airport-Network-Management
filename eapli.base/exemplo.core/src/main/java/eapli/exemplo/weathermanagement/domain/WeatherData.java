package eapli.exemplo.weathermanagement.domain;

import eapli.exemplo.aircontrolarea.domain.AreaCode;
import eapli.framework.domain.model.AggregateRoot;
import jakarta.persistence.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Entity
@Table(name = "WEATHER_DATA", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"area_code", "reference_date", "source"})
})
public class WeatherData implements AggregateRoot<Long> {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @Embedded
    @AttributeOverride(name = "code", column = @Column(name = "area_code", nullable = false))
    private AreaCode areaCode;

    @Column(name = "reference_date", nullable = false)
    private LocalDate referenceDate;

    @Column(nullable = false)
    private String source;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "WEATHER_DATA_CONDITIONS", joinColumns = @JoinColumn(name = "weather_data_id"))
    private List<AreaWeatherCondition> conditions = new ArrayList<>();

    protected WeatherData() {
    }

    public WeatherData(final AreaCode areaCode, final LocalDate referenceDate, final String source,
                       final List<AreaWeatherCondition> conditions) {
        if (areaCode == null) {
            throw new IllegalArgumentException("O código da área é obrigatório.");
        }
        if (referenceDate == null) {
            throw new IllegalArgumentException("A data de referência é obrigatória.");
        }
        if (source == null || source.trim().isEmpty()) {
            throw new IllegalArgumentException("A fonte dos dados meteorológicos é obrigatória.");
        }
        if (conditions == null || conditions.isEmpty()) {
            throw new IllegalArgumentException("Os dados meteorológicos devem conter pelo menos uma condição.");
        }
        this.areaCode = areaCode;
        this.referenceDate = referenceDate;
        this.source = source.trim();
        this.conditions = new ArrayList<>(conditions);
    }

    public AreaCode areaCode() {
        return areaCode;
    }

    public LocalDate referenceDate() {
        return referenceDate;
    }

    public String source() {
        return source;
    }

    public List<AreaWeatherCondition> conditions() {
        return Collections.unmodifiableList(conditions);
    }

    @Override
    public boolean sameAs(final Object other) {
        if (!(other instanceof WeatherData)) {
            return false;
        }
        final WeatherData that = (WeatherData) other;
        return this.areaCode.equals(that.areaCode)
                && this.referenceDate.equals(that.referenceDate)
                && this.source.equals(that.source);
    }

    @Override
    public Long identity() {
        return id;
    }
}
