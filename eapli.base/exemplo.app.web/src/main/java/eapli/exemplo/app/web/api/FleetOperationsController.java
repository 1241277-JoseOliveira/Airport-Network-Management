package eapli.exemplo.app.web.api;

import eapli.exemplo.aircraftmanagement.application.AddAircraftController;
import eapli.exemplo.aircraftmanagement.application.RetireAircraftController;
import eapli.exemplo.aircraftmanagement.domain.AircraftRegistration;
import eapli.exemplo.aircraftmanagement.domain.OperationalStatus;
import eapli.exemplo.app.web.support.EntityMappers;
import eapli.exemplo.app.web.support.WebApiRunner;
import eapli.exemplo.companymanagement.domain.IataCode;
import eapli.exemplo.infrastructure.persistence.PersistenceContext;
import eapli.exemplo.pilotmanagement.application.AddPilotController;
import eapli.exemplo.pilotmanagement.application.DeactivatePilotController;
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
@RequestMapping("/api/fleet/operations")
public class FleetOperationsController {

    private final WebApiRunner runner;

    public FleetOperationsController(final WebApiRunner runner) {
        this.runner = runner;
    }

    @GetMapping("/models")
    public List<Map<String, Object>> models(final HttpServletRequest request) {
        return runner.run(request, () -> EntityMappers.mapAll(
                new AddAircraftController().getAircraftModels(), EntityMappers::aircraftModel));
    }

    @GetMapping("/companies")
    public List<Map<String, Object>> companies(final HttpServletRequest request) {
        return runner.run(request, () -> EntityMappers.mapAll(
                new AddAircraftController().airTransportCompaniesForFleetRegistration(), EntityMappers::company));
    }

    @PostMapping("/add-aircraft")
    public Map<String, Object> addAircraft(@RequestBody final Map<String, Object> body, final HttpServletRequest request) {
        return runner.run(request, () -> {
            final var modelRepo = PersistenceContext.repositories().aircraftModels();
            final var companyRepo = PersistenceContext.repositories().companies();
            final var model = modelRepo.ofIdentity(Long.parseLong(body.get("modelId").toString()))
                    .orElseThrow(() -> new IllegalArgumentException("Model not found"));
            final var company = companyRepo.ofIdentity(new IataCode(body.get("companyIata").toString()))
                    .orElseThrow(() -> new IllegalArgumentException("Company not found"));
            return EntityMappers.aircraft(new AddAircraftController().addAircraft(
                    body.get("regNumber").toString(), model, company,
                    body.get("engine").toString(),
                    intVal(body, "firstClass"), intVal(body, "businessClass"), intVal(body, "economyClass"),
                    body.get("countryCode").toString(),
                    OperationalStatus.valueOf(body.get("status").toString().toUpperCase())));
        });
    }

    @PostMapping("/retire-aircraft")
    public Map<String, Object> retireAircraft(@RequestBody final Map<String, String> body, final HttpServletRequest request) {
        return runner.run(request, () -> EntityMappers.aircraft(
                new RetireAircraftController().retireAircraft(new AircraftRegistration(body.get("registration")))));
    }

    @GetMapping("/pilot-models")
    public List<Map<String, Object>> pilotModels(final HttpServletRequest request) {
        return runner.run(request, () -> EntityMappers.mapAll(
                new AddPilotController().getAvailableAircraftModels(), EntityMappers::aircraftModel));
    }

    @PostMapping("/add-pilot")
    public Map<String, Object> addPilot(@RequestBody final Map<String, Object> body, final HttpServletRequest request) {
        return runner.run(request, () -> {
            @SuppressWarnings("unchecked")
            final List<Number> ids = (List<Number>) body.get("certifiedModelIds");
            final Set<Long> modelIds = ids.stream().map(Number::longValue).collect(Collectors.toSet());
            final var pilot = new AddPilotController().addPilot(
                    str(body, "username"), str(body, "password"), str(body, "firstName"),
                    str(body, "lastName"), str(body, "email"), str(body, "phoneNumber"),
                    str(body, "companyIata"), modelIds);
            return Map.of("username", pilot.systemUsername().toString(), "company", pilot.companyIataCode().toString());
        });
    }

    @GetMapping("/active-pilots")
    public List<Map<String, Object>> activePilots(final HttpServletRequest request) {
        return runner.run(request, () -> new DeactivatePilotController().activePilotsOfMyCompany().stream()
                .map(EntityMappers::pilot).toList());
    }

    @PostMapping("/deactivate-pilot")
    public Map<String, Object> deactivatePilot(@RequestBody final Map<String, String> body, final HttpServletRequest request) {
        return runner.run(request, () -> EntityMappers.pilot(
                new DeactivatePilotController().deactivatePilot(body.get("username"))));
    }

    private static int intVal(final Map<String, Object> b, final String k) {
        return Integer.parseInt(b.get(k).toString());
    }

    private static String str(final Map<String, Object> b, final String k) {
        return b.get(k).toString();
    }
}
