package eapli.exemplo.weathermanagement.dto;

import eapli.framework.representations.dto.DTO;

import java.time.LocalDate;
import java.util.List;

/**
 * Data Transfer Object for the {@link eapli.exemplo.weathermanagement.domain.WeatherData}
 * aggregate.
 * <p>
 * This DTO is the only representation that crosses the Application Layer boundary
 * towards the Presentation Layer (UI). All fields are {@code public final} —
 * the DTO is immutable by design.
 * </p>
 *
 * @author US043
 */
@DTO
public class WeatherDataDTO {

    /** The area code of the Air Control Area this data refers to. */
    public final String areaCode;

    /** The reference date of the weather data. */
    public final LocalDate referenceDate;

    /** The source of the weather data (e.g. MANUAL, CW, HP). */
    public final String source;

    /** Human-readable summary of each weather condition. */
    public final List<String> conditions;

    public WeatherDataDTO(final String areaCode, final LocalDate referenceDate,
                          final String source, final List<String> conditions) {
        this.areaCode = areaCode;
        this.referenceDate = referenceDate;
        this.source = source;
        this.conditions = conditions;
    }

    @Override
    public String toString() {
        return "Area: " + areaCode
                + " | Date: " + referenceDate
                + " | Source: " + source
                + " | Conditions: " + conditions.size();
    }
}
