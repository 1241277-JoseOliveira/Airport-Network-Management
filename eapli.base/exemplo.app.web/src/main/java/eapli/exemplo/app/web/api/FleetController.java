package eapli.exemplo.app.web.api;

import eapli.exemplo.aircraftmanagement.domain.Aircraft;
import eapli.exemplo.app.web.auth.AuthRequestSupport;
import eapli.exemplo.app.web.auth.WebSessionService;
import eapli.exemplo.app.web.dto.AircraftResponse;
import eapli.exemplo.companymanagement.application.ListCompanyFleetController;
import eapli.exemplo.companymanagement.domain.IataCode;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/fleet")
public class FleetController {

    private final WebSessionService sessionService;

    public FleetController(final WebSessionService sessionService) {
        this.sessionService = sessionService;
    }

    @GetMapping
    public Map<String, Object> listFleet(
            @RequestParam("iataCode") final String iataCode,
            final HttpServletRequest request) {

        final String username = AuthRequestSupport.username(request);

        return sessionService.runWithSession(username, () -> {
            final ListCompanyFleetController controller = new ListCompanyFleetController();
            final Map.Entry<String, List<Aircraft>> result =
                    controller.ListCompanyFleet(new IataCode(iataCode));

            final List<AircraftResponse> fleet = new ArrayList<>();
            for (final Aircraft aircraft : result.getValue()) {
                fleet.add(new AircraftResponse(
                        aircraft.registration().toString(),
                        aircraft.status().toString(),
                        aircraft.company().identity().toString()));
            }

            return Map.of(
                    "message", result.getKey(),
                    "count", fleet.size(),
                    "fleet", fleet);
        });
    }
}
