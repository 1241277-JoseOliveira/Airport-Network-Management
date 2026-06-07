package eapli.exemplo.pilotmanagement.application;

import eapli.exemplo.collaboratormanagement.domain.Collaborator;
import eapli.exemplo.collaboratormanagement.repositories.CollaboratorRepository;
import eapli.exemplo.companymanagement.domain.IataCode;
import eapli.exemplo.infrastructure.persistence.PersistenceContext;
import eapli.exemplo.pilotmanagement.domain.Pilot;
import eapli.exemplo.pilotmanagement.dto.PilotDTO;
import eapli.exemplo.pilotmanagement.dto.PilotDTOAssembler;
import eapli.exemplo.pilotmanagement.repositories.PilotRepository;
import eapli.exemplo.usermanagement.domain.AlSafeRoles;
import eapli.framework.application.UseCaseController;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;

import java.util.Collections;

/**
 * Application Layer Controller for US076 — "List my company's pilot roster".
 * <p>
 * Orchestrates the Use Case following DDD guidelines:
 * <ol>
 *   <li>Enforces authorization via {@link AuthorizationService} — only users
 *       with {@code AIR_TRANSPORT_COMPANY_COLLABORATOR} role may proceed.</li>
 *   <li>Identifies the authenticated collaborator and their company.</li>
 *   <li>Delegates the query to the {@link PilotRepository} specialized finder.</li>
 *   <li>Returns {@link PilotDTO} objects (never entities) to the Presentation Layer.</li>
 * </ol>
 * </p>
 * <p>
 * Design Decisions:
 * <ul>
 *   <li><b>Abstract Factory</b>: Repositories are obtained through
 *       {@link PersistenceContext#repositories()} (default constructor) or injected
 *       (test constructor), never instantiated directly.</li>
 *   <li><b>DTO Anti-corruption</b>: The {@link PilotDTOAssembler} converts domain
 *       entities to DTOs, ensuring aggregate internals never leak.</li>
 *   <li><b>Value Object in Finder</b>: The repository receives {@link IataCode}
 *       (a Value Object), not a primitive String.</li>
 * </ul>
 * </p>
 *
 * @author US076
 */
@UseCaseController
public class ListPilotRosterController {

    private final AuthorizationService authz;
    private final PilotRepository pilotRepo;
    private final CollaboratorRepository collaboratorRepo;
    private final PilotDTOAssembler assembler;

    /**
     * Default constructor — obtains repositories through the Abstract Factory
     * ({@link PersistenceContext}), ensuring decoupling from concrete persistence.
     */
    public ListPilotRosterController() {
        this.authz = AuthzRegistry.authorizationService();
        this.pilotRepo = PersistenceContext.repositories().pilots();
        this.collaboratorRepo = PersistenceContext.repositories().collaborators();
        this.assembler = new PilotDTOAssembler();
    }

    /**
     * Constructor for dependency injection — used primarily in unit tests
     * to inject mocks, following the Dependency Inversion Principle.
     *
     * @param authz            the authorization service
     * @param pilotRepo        the pilot repository
     * @param collaboratorRepo the collaborator repository
     */
    public ListPilotRosterController(final AuthorizationService authz,
                                     final PilotRepository pilotRepo,
                                     final CollaboratorRepository collaboratorRepo) {
        this.authz = authz;
        this.pilotRepo = pilotRepo;
        this.collaboratorRepo = collaboratorRepo;
        this.assembler = new PilotDTOAssembler();
    }

    /**
     * Lists the pilot roster of the authenticated collaborator's company.
     * <p>
     * Execution flow:
     * <ol>
     *   <li>Authorization check — ensures the user has the required role.</li>
     *   <li>Retrieves the authenticated user's username from the session.</li>
     *   <li>Locates the corresponding {@link Collaborator} to determine their company.</li>
     *   <li>Uses the company's IATA code (Value Object) to query the pilot roster.</li>
     *   <li>Converts the result to DTOs via the assembler.</li>
     * </ol>
     * </p>
     *
     * @return an iterable of PilotDTO representing the company's pilot roster
     * @throws IllegalStateException if the user is not authenticated or lacks
     *                                the required role
     * @throws IllegalArgumentException if the collaborator cannot be found for
     *                                   the authenticated user
     */
    public Iterable<PilotDTO> listPilotRoster() {
        // 1. Security enforcement — only ATC Collaborators may access this use case
        authz.ensureAuthenticatedUserHasAnyOf(AlSafeRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR);

        // 2. Obtain the authenticated user's username from the session
        final String loggedUsername = authz.session()
                .map(s -> s.authenticatedUser().username().toString())
                .orElseThrow(() -> new IllegalStateException(
                        "No authenticated session found."));

        // 3–6. Delegate to the shared implementation
        return listPilotRosterForUser(loggedUsername);
    }

    /**
     * Lists the pilot roster for the company of the given collaborator username.
     *
     * <p>This overload is intended for contexts where there is no active
     * {@link eapli.framework.infrastructure.authz.application.AuthzRegistry} session
     * — for example, the embedded TCP server (US078) which maintains its own
     * session via {@link eapli.exemplo.tcpserver.session.SessionManager}.</p>
     *
     * <p>The caller is responsible for having already verified that the
     * {@code username} holds the required role before invoking this method.</p>
     *
     * @param username the system username of the authenticated collaborator
     * @return an iterable of PilotDTO representing the company's pilot roster
     * @throws IllegalArgumentException if no collaborator is found for {@code username}
     */
    public Iterable<PilotDTO> listPilotRosterForUser(final String username) {
        // Locate the Collaborator entity to determine their employer (company)
        final Collaborator collaborator = findCollaboratorByUsername(username);

        // Extract the company IATA code as a Value Object (not a primitive)
        final IataCode companyIataCode = IataCode.valueOf(collaborator.customerReferenceId());

        // Delegate to the repository's specialized finder (Ubiquitous Language)
        final Iterable<Pilot> pilots = pilotRepo.findByCompanyIataCode(companyIataCode);

        // Convert domain entities to DTOs — anti-corruption layer
        return assembler.toDTOList(pilots);
    }

    /**
     * Locates a Collaborator by their system username.
     * <p>
     * Iterates through all collaborators to find a match. This is consistent
     * with the pattern used in {@link AddPilotController#getLoggedInUserCompany()}.
     * </p>
     *
     * @param username the system username to search for
     * @return the matching Collaborator
     * @throws IllegalArgumentException if no collaborator is found
     */
    private Collaborator findCollaboratorByUsername(final String username) {
        for (final Collaborator c : collaboratorRepo.findAll()) {
            if (c.systemUsername().equals(username)) {
                return c;
            }
        }
        throw new IllegalArgumentException(
                "No collaborator found for authenticated user: " + username);
    }
}
