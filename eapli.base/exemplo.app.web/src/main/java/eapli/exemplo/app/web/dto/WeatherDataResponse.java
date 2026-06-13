package eapli.exemplo.app.web.dto;

import java.util.List;

public record WeatherDataResponse(
        String areaCode,
        String referenceDate,
        String source,
        List<String> conditions) {
}
