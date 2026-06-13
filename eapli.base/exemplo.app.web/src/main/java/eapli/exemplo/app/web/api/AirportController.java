package eapli.exemplo.app.web.api;

import eapli.exemplo.aircontrolarea.application.RegisterAirControlAreaController;
import eapli.exemplo.airportmanagement.application.AddAirportController;
import eapli.exemplo.airportmanagement.domain.Coordinates;
import eapli.exemplo.app.web.support.EntityMappers;
import eapli.exemplo.app.web.support.WebApiRunner;
import eapli.exemplo.infrastructure.persistence.PersistenceContext;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/airports")
public class AirportController {

    private final WebApiRunner runner;

    public AirportController(final WebApiRunner runner) {
        this.runner = runner;
    }

    @GetMapping("/areas")
    public List<Map<String, Object>> areas(final HttpServletRequest request) {
        return runner.run(request, () -> EntityMappers.mapAll(
                new AddAirportController().airControlAreas(), EntityMappers::area));
    }

    @GetMapping
    public List<Map<String, Object>> list(final HttpServletRequest request) {
        return runner.run(request, () -> EntityMappers.mapAll(
                PersistenceContext.repositories().airports().findAll(), EntityMappers::airport));
    }

    @PostMapping
    public Map<String, Object> add(@RequestBody final Map<String, Object> body, final HttpServletRequest request) {
        return runner.run(request, () -> {
            final AddAirportController ctrl = new AddAirportController();
            final String areaCode = body.get("areaCode").toString();
            final var area = ctrl.airControlAreas().iterator().hasNext()
                    ? findArea(ctrl, areaCode)
                    : null;
            if (area == null) {
                throw new IllegalArgumentException("Air control area not found: " + areaCode);
            }
            return EntityMappers.airport(ctrl.addAirport(
                    str(body, "iata"), str(body, "icao"), str(body, "locationName"),
                    str(body, "town"), str(body, "country"),
                    dbl(body, "lat"), dbl(body, "lon"), dbl(body, "elevation"), area));
        });
    }

    private static eapli.exemplo.aircontrolarea.domain.AirControlArea findArea(
            final AddAirportController ctrl, final String code) {
        for (final var a : ctrl.airControlAreas()) {
            if (a.areaCode().toString().equals(code)) {
                return a;
            }
        }
        throw new IllegalArgumentException("Area not found: " + code);
    }

    private static String str(final Map<String, Object> b, final String k) {
        return b.get(k).toString();
    }

    private static double dbl(final Map<String, Object> b, final String k) {
        return Double.parseDouble(b.get(k).toString());
    }
}

@RestController
@RequestMapping("/api/air-control-areas")
class AirControlAreaController {

    private final WebApiRunner runner;

    AirControlAreaController(final WebApiRunner runner) {
        this.runner = runner;
    }

    @GetMapping
    public List<Map<String, Object>> list(final HttpServletRequest request) {
        return runner.run(request, () -> EntityMappers.mapAll(
                PersistenceContext.repositories().airControlAreas().findAll(), EntityMappers::area));
    }

    @PostMapping
    public Map<String, Object> register(@RequestBody final Map<String, Object> body, final HttpServletRequest request) {
        return runner.run(request, () -> {
            @SuppressWarnings("unchecked")
            final List<Map<String, Object>> verts = (List<Map<String, Object>>) body.get("vertices");
            final List<Coordinates> vertices = new ArrayList<>();
            for (final Map<String, Object> v : verts) {
                vertices.add(new Coordinates(
                        Double.parseDouble(v.get("lat").toString()),
                        Double.parseDouble(v.get("lon").toString())));
            }
            return EntityMappers.area(new RegisterAirControlAreaController().registerAirControlArea(
                    body.get("code").toString(), vertices,
                    Double.parseDouble(body.get("fuelLitres").toString())));
        });
    }
}
