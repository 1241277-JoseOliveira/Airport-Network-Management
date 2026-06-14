package eapli.exemplo.app.web.api;

import eapli.exemplo.app.web.auth.AuthRequestSupport;
import eapli.exemplo.app.web.auth.WebSessionService;
import eapli.exemplo.app.web.dto.WeatherDataResponse;
import eapli.exemplo.weathermanagement.application.ConsultWeatherDataController;
import eapli.exemplo.weathermanagement.dto.WeatherDataDTO;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/weather")
public class WeatherController {

    private final WebSessionService sessionService;

    public WeatherController(final WebSessionService sessionService) {
        this.sessionService = sessionService;
    }

    @GetMapping("/areas")
    public List<String> areas(final HttpServletRequest request) {
        final String username = AuthRequestSupport.username(request);

        return sessionService.runWithSession(username, () -> {
            final ConsultWeatherDataController controller = new ConsultWeatherDataController();
            final List<String> codes = new ArrayList<>();
            controller.airControlAreas().forEach(area -> codes.add(area.areaCode().toString()));
            return codes;
        });
    }

    @GetMapping
    public List<WeatherDataResponse> consult(
            @RequestParam("areaCode") final String areaCode,
            @RequestParam(value = "date", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) final LocalDate date,
            final HttpServletRequest request) {

        final String username = AuthRequestSupport.username(request);

        return sessionService.runWithSession(username, () -> {
            final ConsultWeatherDataController controller = new ConsultWeatherDataController();
            final List<WeatherDataDTO> data;
            if (date != null) {
                data = controller.consultWeatherData(areaCode, date);
            } else {
                data = controller.consultWeatherData(areaCode);
            }

            final List<WeatherDataResponse> result = new ArrayList<>();
            for (final WeatherDataDTO dto : data) {
                result.add(new WeatherDataResponse(
                        dto.areaCode,
                        dto.referenceDate.toString(),
                        dto.source,
                        dto.conditions));
            }
            return result;
        });
    }
}
