package eapli.exemplo.app.web.api;

import eapli.exemplo.aircraftmanagement.application.AddAircraftEngineModelController;
import eapli.exemplo.aircraftmanagement.application.AddEngineModeltoAircraftController;
import eapli.exemplo.aircraftmanagement.application.CreateAircraftModelController;
import eapli.exemplo.aircraftmanagement.application.RemoveEngineModelController;
import eapli.exemplo.aircraftmanagement.domain.AircraftType;
import eapli.exemplo.aircraftmanagement.domain.EngineFuelType;
import eapli.exemplo.aircraftmanagement.domain.EngineType;
import eapli.exemplo.app.web.support.EntityMappers;
import eapli.exemplo.app.web.support.WebApiRunner;
import eapli.exemplo.infrastructure.persistence.PersistenceContext;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/aircraft")
public class AircraftManagementController {

    private final WebApiRunner runner;

    public AircraftManagementController(final WebApiRunner runner) {
        this.runner = runner;
    }

    @GetMapping("/models")
    public List<Map<String, Object>> models(final HttpServletRequest request) {
        return runner.run(request, () -> EntityMappers.mapAll(
                PersistenceContext.repositories().aircraftModels().findAll(), EntityMappers::aircraftModel));
    }

    @GetMapping("/engines")
    public List<Map<String, Object>> engines(final HttpServletRequest request) {
        return runner.run(request, () -> EntityMappers.mapAll(
                new CreateAircraftModelController().getAvailableEngineModels(), EntityMappers::engineModel));
    }

    @GetMapping("/manufacturers")
    public List<String> manufacturers(final HttpServletRequest request) {
        return runner.run(request, () -> new java.util.ArrayList<>(new CreateAircraftModelController().getAvailableManufacturers()));
    }

    @PostMapping("/models")
    public Map<String, Object> createModel(@RequestBody final Map<String, Object> body, final HttpServletRequest request) {
        return runner.run(request, () -> {
            @SuppressWarnings("unchecked")
            final List<String> engines = (List<String>) body.get("engines");
            final Set<String> engineSet = engines == null ? Set.of() : new HashSet<>(engines);
            return EntityMappers.aircraftModel(new CreateAircraftModelController().createAircraftModel(
                    str(body, "modelName"), str(body, "manufacturer"),
                    AircraftType.valueOf(str(body, "type").toUpperCase()), str(body, "motorization"),
                    dbl(body, "emptyWeight"), dbl(body, "mtow"), dbl(body, "maxFuel"),
                    dbl(body, "ceiling"), dbl(body, "speed"), dbl(body, "wingArea"),
                    dbl(body, "cd"), dbl(body, "cl"), engineSet, intVal(body, "maxPassengerCapacity")));
        });
    }

    @PostMapping("/engines")
    public Map<String, Object> createEngine(@RequestBody final Map<String, Object> body, final HttpServletRequest request) {
        return runner.run(request, () -> EntityMappers.engineModel(new AddAircraftEngineModelController().addAircraftEngineModel(
                str(body, "modelName"), str(body, "manufacturer"),
                EngineType.valueOf(str(body, "type").toUpperCase()), dbl(body, "power"),
                EngineFuelType.valueOf(str(body, "fuelType").toUpperCase()), dbl(body, "efficiency"))));
    }

    @PostMapping("/models/add-engine")
    public Map<String, Object> addEngineToModel(@RequestBody final Map<String, String> body, final HttpServletRequest request) {
        return runner.run(request, () -> EntityMappers.aircraftModel(
                new AddEngineModeltoAircraftController().addEngineModelToAircraft(
                        body.get("aircraftModelId"), body.get("engineModelId"))));
    }

    @PostMapping("/models/remove-engine")
    public Map<String, Object> removeEngine(@RequestBody final Map<String, String> body, final HttpServletRequest request) {
        return runner.run(request, () -> {
            final var result = new RemoveEngineModelController().RemoveEngineModel(
                    body.get("engineModel"), Long.parseLong(body.get("aircraftModelId")));
            return Map.of("message", result.getKey(), "success", result.getValue());
        });
    }

    private static String str(final Map<String, Object> b, final String k) {
        return b.get(k).toString();
    }

    private static double dbl(final Map<String, Object> b, final String k) {
        return Double.parseDouble(b.get(k).toString());
    }

    private static int intVal(final Map<String, Object> b, final String k) {
        return Integer.parseInt(b.get(k).toString());
    }
}
