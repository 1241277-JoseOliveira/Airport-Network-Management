package eapli.exemplo.app.web.api;

import eapli.exemplo.app.web.auth.AuthRequestSupport;
import eapli.exemplo.app.web.auth.WebSessionService;
import eapli.exemplo.app.web.dto.PilotResponse;
import eapli.exemplo.pilotmanagement.application.ListPilotRosterController;
import eapli.exemplo.pilotmanagement.dto.PilotDTO;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/pilots")
public class PilotController {

    private final WebSessionService sessionService;

    public PilotController(final WebSessionService sessionService) {
        this.sessionService = sessionService;
    }

    @GetMapping("/roster")
    public List<PilotResponse> roster(final HttpServletRequest request) {
        final String username = AuthRequestSupport.username(request);

        return sessionService.runWithSession(username, () -> {
            final ListPilotRosterController controller = new ListPilotRosterController();
            final Iterable<PilotDTO> pilots = controller.listPilotRosterForUser(username);

            final List<PilotResponse> result = new ArrayList<>();
            for (final PilotDTO dto : pilots) {
                result.add(new PilotResponse(
                        dto.systemUsername,
                        dto.companyIataCode,
                        dto.certifiedModelsCount,
                        dto.active));
            }
            return result;
        });
    }
}
