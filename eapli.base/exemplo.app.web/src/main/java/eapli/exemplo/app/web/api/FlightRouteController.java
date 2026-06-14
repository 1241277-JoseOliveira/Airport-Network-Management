package eapli.exemplo.app.web.api;

import eapli.exemplo.app.web.support.WebApiRunner;
import eapli.exemplo.flightmanagement.application.CreateFlightController;
import eapli.exemplo.flightplanmanagement.application.CreateFlightRouteController;
import eapli.exemplo.flightplanmanagement.application.DeleteFlightRouteController;
import eapli.exemplo.flightplanmanagement.domain.RouteDesignator;
import eapli.exemplo.infrastructure.persistence.PersistenceContext;
import eapli.exemplo.airportmanagement.domain.IataCode;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import eapli.exemplo.aircraftmanagement.domain.AircraftRegistration;

@RestController
@RequestMapping("/api/routes")
public class FlightRouteController {

    private final WebApiRunner runner;

    public FlightRouteController(final WebApiRunner runner) {
        this.runner = runner;
    }

    @PostMapping
    public Map<String, String> create(@RequestBody final Map<String, String> body, final HttpServletRequest request) {
        return runner.run(request, () -> {
            final var airportRepo = PersistenceContext.repositories().airports();
            final var origin = airportRepo.ofIdentity(new IataCode(body.get("originIata")))
                    .orElseThrow(() -> new IllegalArgumentException("Origin airport not found"));
            final var dest = airportRepo.ofIdentity(new IataCode(body.get("destIata")))
                    .orElseThrow(() -> new IllegalArgumentException("Destination airport not found"));
            final var route = new CreateFlightRouteController().registerFlightRoute(
                    new RouteDesignator(body.get("designator")), origin, dest);
            return Map.of("designator", route.getDesignator().toString(),
                    "origin", route.getStartAirport().identity().toString(),
                    "destination", route.getEndAirport().identity().toString());
        });
    }

    @PostMapping("/delete")
    public Map<String, Object> delete(@RequestBody final Map<String, String> body, final HttpServletRequest request) {
        return runner.run(request, () -> {
            final var routeRepo = PersistenceContext.repositories().flightRoutes();
            eapli.exemplo.flightplanmanagement.domain.FlightRoute route = null;
            for (final var r : routeRepo.findAll()) {
                if (r.getDesignator().toString().equalsIgnoreCase(body.get("designator"))) {
                    route = r;
                    break;
                }
            }
            if (route == null) {
                throw new IllegalArgumentException("Route not found");
            }
            routeRepo.remove(route);
            return Map.of("deleted", 1);
        });
    }
}

@RestController
@RequestMapping("/api/flights")
class FlightController {

    private final WebApiRunner runner;

    FlightController(final WebApiRunner runner) {
        this.runner = runner;
    }

    @GetMapping("/aircraft")
    public List<Map<String, Object>> assignableAircraft(final HttpServletRequest request) {
        return runner.run(request, () -> {
            final List<Map<String, Object>> list = new java.util.ArrayList<>();
            for (final var a : new CreateFlightController().assignableAircraft()) {
                list.add(Map.of(
                        "registration", a.registration().toString(),
                        "company", a.company().identity().toString(),
                        "model", a.model().modelName()));
            }
            return list;
        });
    }

    @PostMapping
    public Map<String, String> create(@RequestBody final Map<String, String> body, final HttpServletRequest request) {
        return runner.run(request, () -> {
            final var routeRepo = PersistenceContext.repositories().flightRoutes();
            eapli.exemplo.flightplanmanagement.domain.FlightRoute route = null;
            for (final var r : routeRepo.findAll()) {
                if (r.getDesignator().toString().equalsIgnoreCase(body.get("routeDesignator"))) {
                    route = r;
                    break;
                }
            }
            if (route == null) {
                throw new IllegalArgumentException("Route not found");
            }
            final var flight = new CreateFlightController().createFlight(
                    new AircraftRegistration(body.get("aircraftRegistration")),
                    route, LocalDateTime.parse(body.get("scheduledDeparture")));
            return Map.of("id", String.valueOf(flight.identity()), "route", flight.flightRoute().toString());
        });
    }
}
