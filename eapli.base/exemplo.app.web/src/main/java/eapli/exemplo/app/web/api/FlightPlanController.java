package eapli.exemplo.app.web.api;

import eapli.exemplo.app.web.support.EntityMappers;
import eapli.exemplo.app.web.support.FlightPlanCreationService;
import eapli.exemplo.app.web.support.WebApiRunner;
import eapli.exemplo.flightplanmanagement.application.ImportFlightPlanController;
import eapli.exemplo.flightplanmanagement.application.InsertFlightWeatherDataController;
import eapli.exemplo.flightplanmanagement.application.ValidateFlightPlanController;
import eapli.exemplo.flightplanmanagement.domain.FlightPlan;
import eapli.exemplo.infrastructure.persistence.PersistenceContext;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/flight-plans")
public class FlightPlanController {

    private static final ObjectMapper MAPPER = new ObjectMapper();
    private final WebApiRunner runner;

    public FlightPlanController(final WebApiRunner runner) {
        this.runner = runner;
    }

    @GetMapping
    public List<Map<String, Object>> list(
            @RequestParam(value = "filter", defaultValue = "ALL_ELIGIBLE") final String filter,
            final HttpServletRequest request) {
        return runner.run(request, () -> {
            final List<FlightPlan> plans = new ArrayList<>();
            if ("DRAFT".equalsIgnoreCase(filter)) {
                new ValidateFlightPlanController().listDraftFlightPlans().forEach(plans::add);
            } else {
                plans.addAll(new InsertFlightWeatherDataController().listFlightPlans());
            }
            return plans.stream().map(EntityMappers::flightPlanSummary).toList();
        });
    }

    @PostMapping
    public Map<String, Object> create(@RequestBody final JsonNode body, final HttpServletRequest request) {
        return runner.run(request, () -> {
            final FlightPlan fp = FlightPlanCreationService.createFromJson(body);
            return EntityMappers.flightPlanSummary(fp);
        });
    }

    @PostMapping("/import")
    public Map<String, Object> importPlan(
            @RequestParam("file") final org.springframework.web.multipart.MultipartFile file,
            @RequestParam(value = "aircraftRegistration", defaultValue = "") final String aircraftRegistration,
            final HttpServletRequest request) {
        return runner.run(request, () -> {
            try {
                final java.nio.file.Path tempFile = java.nio.file.Files.createTempFile("flightplan_", ".txt");
                file.transferTo(tempFile.toFile());
                final FlightPlan fp = new ImportFlightPlanController().importFlightPlan(
                        tempFile.toString(), aircraftRegistration);
                java.nio.file.Files.deleteIfExists(tempFile);
                return EntityMappers.flightPlanSummary(fp);
            } catch (Exception e) {
                throw new IllegalStateException("Import failed: " + e.getMessage(), e);
            }
        });
    }

    @PostMapping("/validate")
    public Map<String, Object> validate(@RequestBody final Map<String, String> body, final HttpServletRequest request) {
        return runner.run(request, () -> {
            try {
                final String designator = body.get("flightPlanId");
                FlightPlan plan = null;
                for (final FlightPlan p : new ValidateFlightPlanController().listDraftFlightPlans()) {
                    if (p.flightDesignator().value().equalsIgnoreCase(designator)) {
                        plan = p;
                        break;
                    }
                }
                if (plan == null) {
                    throw new IllegalArgumentException("Flight plan not found or not DRAFT: " + designator);
                }
                final var result = new ValidateFlightPlanController().validateFlightPlan(plan);
                return Map.of(
                        "passed", result.passed(),
                        "report", result.rawReport() != null ? result.rawReport() : result.toString());
            } catch (Exception e) {
                throw new IllegalStateException("Validation failed: " + e.getMessage(), e);
            }
        });
    }

    @PostMapping("/insert-weather")
    public Map<String, String> insertWeather(@RequestBody final Map<String, String> body, final HttpServletRequest request) {
        return runner.run(request, () -> {
            FlightPlan plan = null;
            for (final FlightPlan p : PersistenceContext.repositories().flightPlans().findAll()) {
                if (p.flightDesignator().value().equalsIgnoreCase(body.get("flightDesignator"))) {
                    plan = p;
                    break;
                }
            }
            if (plan == null) {
                throw new IllegalArgumentException("Flight plan not found: " + body.get("flightDesignator"));
            }
            return Map.of("message", new InsertFlightWeatherDataController().applyWeatherToFlightPlan(plan));
        });
    }
    @GetMapping("/concurrency-blocks")
    public Map<String, List<Map<String, Object>>> getConcurrencyBlocks(final HttpServletRequest request) {
        return runner.run(request, () -> {
            Map<String, List<FlightPlan>> blocks = new ValidateFlightPlanController().groupDraftFlightPlansByConcurrency();
            Map<String, List<Map<String, Object>>> result = new java.util.TreeMap<>();
            for (Map.Entry<String, List<FlightPlan>> entry : blocks.entrySet()) {
                result.put(entry.getKey(), entry.getValue().stream().map(EntityMappers::flightPlanSummary).toList());
            }
            return result;
        });
    }

    @PostMapping("/validate-batch")
    public Map<String, Object> validateBatch(@RequestBody final Map<String, List<String>> body, final HttpServletRequest request) {
        return runner.run(request, () -> {
            try {
                final List<String> designators = body.get("flightPlanIds");
                if (designators == null || designators.isEmpty()) {
                    throw new IllegalArgumentException("No flight plans selected.");
                }
                List<FlightPlan> plansToValidate = new ArrayList<>();
                for (final FlightPlan p : new ValidateFlightPlanController().listDraftFlightPlans()) {
                    if (designators.contains(p.flightDesignator().value())) {
                        plansToValidate.add(p);
                    }
                }
                if (plansToValidate.isEmpty()) {
                    throw new IllegalArgumentException("No matching DRAFT flight plans found.");
                }
                final var result = new ValidateFlightPlanController().validateFlightPlansBatch(plansToValidate);
                return Map.of(
                        "passed", result.passed(),
                        "report", result.rawReport() != null ? result.rawReport() : result.toString());
            } catch (Exception e) {
                throw new IllegalStateException("Batch validation failed: " + e.getMessage(), e);
            }
        });
    }
}
