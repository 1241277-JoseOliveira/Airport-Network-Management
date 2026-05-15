package eapli.exemplo.weathermanagement.domain;

import eapli.exemplo.aircontrolarea.domain.AreaCode;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class WeatherDataTest {

    private AreaWeatherCondition validCondition() {
        return new AreaWeatherCondition(
                new WindCondition(5.0, 180.0),
                new Visibility(10.0),
                new Precipitation(PrecipitationType.NONE, 0.0),
                new Temperature(15.0));
    }

    @Test
    void ensureValidWeatherDataIsCreated() {
        final List<AreaWeatherCondition> conditions = new ArrayList<>();
        conditions.add(validCondition());

        final WeatherData data = new WeatherData(
                new AreaCode("EUR01"),
                LocalDate.of(2026, 5, 15),
                "MANUAL",
                conditions);

        assertNotNull(data);
        assertEquals(1, data.conditions().size());
    }

    @Test
    void ensureConditionsCannotBeEmpty() {
        assertThrows(IllegalArgumentException.class, () ->
                new WeatherData(
                        new AreaCode("EUR01"),
                        LocalDate.now(),
                        "MANUAL",
                        Collections.emptyList()));
    }

    @Test
    void ensureConditionsCannotBeNull() {
        assertThrows(IllegalArgumentException.class, () ->
                new WeatherData(
                        new AreaCode("EUR01"),
                        LocalDate.now(),
                        "MANUAL",
                        null));
    }

    @Test
    void ensureSourceCannotBeEmpty() {
        assertThrows(IllegalArgumentException.class, () ->
                new WeatherData(
                        new AreaCode("EUR01"),
                        LocalDate.now(),
                        "  ",
                        List.of(validCondition())));
    }
}
