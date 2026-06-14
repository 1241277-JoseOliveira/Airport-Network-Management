package eapli.exemplo.app.web.api;

import eapli.exemplo.app.web.support.EntityMappers;
import eapli.exemplo.app.web.support.WebApiRunner;
import eapli.exemplo.flightmanagement.application.GenerateSimulationReportController;
import eapli.exemplo.reporting.application.GenerateMonthlyReportController;
import eapli.exemplo.weathermanagement.application.ImportBulkWeatherDataController;
import eapli.exemplo.weathermanagement.application.RegisterWeatherDataController;
import eapli.exemplo.weathermanagement.domain.PrecipitationType;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Map;

@RestController
@RequestMapping("/api/reports")
public class ReportingController {

    private final WebApiRunner runner;

    public ReportingController(final WebApiRunner runner) {
        this.runner = runner;
    }

    @PostMapping("/monthly")
    public Map<String, String> monthly(@RequestBody final Map<String, String> body, final HttpServletRequest request) {
        return runner.run(request, () -> Map.of("report",
                new GenerateMonthlyReportController().generateReport(
                        YearMonth.parse(body.get("month")), body.get("areaCode"))));
    }

    @PostMapping("/simulation")
    public Map<String, String> simulation(@RequestBody final Map<String, String> body, final HttpServletRequest request) {
        return runner.run(request, () -> {
            try {
                final String output = new GenerateSimulationReportController().loadReportAndGenerateMarkdown(
                        body.get("textReportPath"), body.get("outputMdPath"));
                return Map.of("outputPath", output, "status", "generated");
            } catch (Exception e) {
                throw new IllegalStateException("Failed to generate simulation report: " + e.getMessage(), e);
            }
        });
    }
}

@RestController
@RequestMapping("/api/weather/operations")
class WeatherOperationsController {

    private final WebApiRunner runner;

    WeatherOperationsController(final WebApiRunner runner) {
        this.runner = runner;
    }

    @PostMapping("/register")
    public Map<String, Object> register(@RequestBody final Map<String, Object> body, final HttpServletRequest request) {
        return runner.run(request, () -> {
            final var data = new RegisterWeatherDataController().registerWeatherData(
                    body.get("areaCode").toString(),
                    LocalDate.parse(body.get("date").toString()),
                    body.getOrDefault("source", "MANUAL").toString(),
                    dbl(body, "windSpeedMs"), dbl(body, "windDirectionDeg"), dbl(body, "visibilityKm"),
                    PrecipitationType.valueOf(body.get("precipitationType").toString().toUpperCase()),
                    dbl(body, "precipitationIntensity"), dbl(body, "temperatureCelsius"));
            return Map.of(
                    "areaCode", data.areaCode().toString(),
                    "date", data.referenceDate().toString(),
                    "source", data.source());
        });
    }

    @PostMapping("/import-bulk")
    public Map<String, Object> importBulk(@RequestParam("file") final MultipartFile file, final HttpServletRequest request) {
        return runner.run(request, () -> {
            try {
                final Path tempFile = Files.createTempFile("weather_bulk_", ".csv");
                file.transferTo(tempFile.toFile());
                final var result = EntityMappers.bulkImportResult(
                        new ImportBulkWeatherDataController().importFromFile(tempFile.toString()));
                Files.deleteIfExists(tempFile);
                return result;
            } catch (Exception e) {
                throw new IllegalStateException("Failed to process uploaded file: " + e.getMessage(), e);
            }
        });
    }

    private static double dbl(final Map<String, Object> b, final String k) {
        return Double.parseDouble(b.get(k).toString());
    }
}
