package eapli.exemplo.pilotmanagement.application;

import eapli.exemplo.collaboratormanagement.domain.Collaborator;
import eapli.exemplo.collaboratormanagement.repositories.CollaboratorRepository;
import eapli.exemplo.companymanagement.domain.IataCode;
import eapli.exemplo.flightplanmanagement.repositories.FlightPlanRepository;
import eapli.exemplo.infrastructure.persistence.PersistenceContext;
import eapli.exemplo.pilotmanagement.domain.Pilot;
import eapli.exemplo.pilotmanagement.dto.PilotDTO;
import eapli.exemplo.pilotmanagement.repositories.PilotRepository;
import eapli.exemplo.usermanagement.domain.AlSafeRoles;
import eapli.framework.application.UseCaseController;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import eapli.framework.infrastructure.authz.domain.model.Username;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Application Layer Controller for US077 — Deactivate a Pilot.
 * <p>
 * Enforces the business rule: a pilot cannot be deactivated if they have
 * active flight plans assigned (i.e., flights not in CANCELLED or REJECTED state).
 * </p>
 *
 * @author US077
 */
@UseCaseController
public class DeactivatePilotController {

    private final AuthorizationService authz;
    private final PilotRepository pilotRepo;
    private final FlightPlanRepository flightPlanRepo;
    private final CollaboratorRepository collaboratorRepo;

    public DeactivatePilotController() {
        this.authz = AuthzRegistry.authorizationService();
        this.pilotRepo = PersistenceContext.repositories().pilots();
        this.flightPlanRepo = PersistenceContext.repositories().flightPlans();
        this.collaboratorRepo = PersistenceContext.repositories().collaborators();

    }

    public DeactivatePilotController(final AuthorizationService authz,
                                     final PilotRepository pilotRepo,
                                     final FlightPlanRepository flightPlanRepo, CollaboratorRepository collaboratorRepo) {
        this.authz = authz;
        this.pilotRepo = pilotRepo;
        this.flightPlanRepo = flightPlanRepo;
        this.collaboratorRepo = collaboratorRepo;
    }

    /**
     * Returns all active pilots belonging to the logged-in user's company,
     * as DTOs for display in the UI.
     *
     * @return list of PilotDTOs for active pilots in the company
     */
    public List<PilotDTO> activePilotsOfMyCompany() {
        authz.ensureAuthenticatedUserHasAnyOf(
                AlSafeRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR,
                AlSafeRoles.ADMIN,
                AlSafeRoles.POWER_USER);

        final String companyIata = loggedInUserCompany();
        final IataCode iataCode = IataCode.valueOf(companyIata);

        final List<PilotDTO> result = new ArrayList<>();
        for (Pilot p : pilotRepo.findByCompanyIataCode(iataCode)) {
            if (p.isActive()) {
                result.add(toDTO(p));
            }
        }
        return result;
    }

    /**
     * Deactivates a pilot identified by their system username.
     * <p>
     * Business rule (AC1): deactivation is rejected if the pilot has any
     * flights assigned whose FlightPlan is not CANCELLED or REJECTED.
     * </p>
     *
     * @param pilotUsername the system username of the pilot to deactivate
     * @return the updated PilotDTO after deactivation
     * @throws IllegalArgumentException if the pilot is not found
     * @throws IllegalStateException    if the pilot has active flight plans assigned
     */
    public PilotDTO deactivatePilot(final String pilotUsername) {
        authz.ensureAuthenticatedUserHasAnyOf(
                AlSafeRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR,
                AlSafeRoles.ADMIN,
                AlSafeRoles.POWER_USER);

        final Optional<Pilot> maybePilot = pilotRepo.findByUsername(pilotUsername);
        if (maybePilot.isEmpty()) {
            throw new IllegalArgumentException("Pilot '" + pilotUsername + "' not found.");
        }

        final Pilot pilot = maybePilot.get();

        if (flightPlanRepo.existsActiveFlightPlansForPilot(Username.valueOf(pilotUsername))) {
            throw new IllegalStateException(
                    "Cannot deactivate pilot '" + pilotUsername
                    + "': they have active flight plans assigned.");
        }

        pilot.deactivate();
        final Pilot saved = pilotRepo.save(pilot);
        return toDTO(saved);
    }



    public PilotDTO deactivatePilotForTcp(final String pilotUsername) {
        // TCP handler already verifies role
        final Optional<Pilot> maybePilot = pilotRepo.findByUsername(pilotUsername);
        if (maybePilot.isEmpty()) {
            throw new IllegalArgumentException("Pilot '" + pilotUsername + "' not found.");
        }

        final Pilot pilot = maybePilot.get();

        if (flightPlanRepo.existsActiveFlightPlansForPilot(Username.valueOf(pilotUsername))) {
            throw new IllegalStateException(
                    "Cannot deactivate pilot '" + pilotUsername
                    + "': they have active flight plans assigned.");
        }

        pilot.deactivate();
        final Pilot saved = pilotRepo.save(pilot);
        return toDTO(saved);
    }

    private String loggedInUserCompany() {
        final String loggedUsername = authz.session()
                .map(s -> s.authenticatedUser().username().toString())
                .orElseThrow(() -> new IllegalStateException("No authenticated session."));

        final Collaborator collaborator = collaboratorRepo.findByUsername(loggedUsername)
                .orElseThrow(() -> new IllegalStateException("No company found for user: " + loggedUsername));
        return collaborator.customerReferenceId();
    }

    private PilotDTO toDTO(final Pilot pilot) {
        return new PilotDTO(
                pilot.systemUsername(),
                pilot.companyIataCode().toString(),
                pilot.certifiedAircraftModels().size(),
                pilot.isActive());
    }
}
