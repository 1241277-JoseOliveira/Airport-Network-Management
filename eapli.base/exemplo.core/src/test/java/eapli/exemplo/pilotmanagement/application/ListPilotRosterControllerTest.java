package eapli.exemplo.pilotmanagement.application;

import eapli.exemplo.collaboratormanagement.domain.Collaborator;
import eapli.exemplo.collaboratormanagement.repositories.CollaboratorRepository;
import eapli.exemplo.companymanagement.domain.IataCode;
import eapli.exemplo.pilotmanagement.domain.Pilot;
import eapli.exemplo.pilotmanagement.dto.PilotDTO;
import eapli.exemplo.pilotmanagement.repositories.PilotRepository;
import eapli.exemplo.usermanagement.domain.AlSafeRoles;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;
import eapli.framework.infrastructure.authz.domain.model.Username;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link ListPilotRosterController} — US076.
 * <p>
 * Uses Mockito to mock the Repository and Authorization dependencies,
 * isolating the controller logic. All tests follow AAA (Arrange-Act-Assert)
 * convention with explicit section comments.
 * </p>
 * <p>
 * Coverage strategy:
 * <ol>
 *   <li>Authorization enforcement (role check)</li>
 *   <li>Missing session handling</li>
 *   <li>Collaborator not found</li>
 *   <li>Empty roster (valid but no pilots)</li>
 *   <li>Normal flow with pilots returned</li>
 *   <li>Cross-company isolation (only own company's pilots)</li>
 *   <li>DTO conversion correctness</li>
 * </ol>
 * </p>
 *
 * @author US076
 */
class ListPilotRosterControllerTest {

    @Mock
    private AuthorizationService authz;
    @Mock
    private PilotRepository pilotRepo;
    @Mock
    private CollaboratorRepository collaboratorRepo;

    private ListPilotRosterController controller;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        controller = new ListPilotRosterController(authz, pilotRepo, collaboratorRepo);
    }

    // -------------------------------------------------------------------------
    // Helper methods to reduce boilerplate in test setup
    // -------------------------------------------------------------------------

    /**
     * Configures the mocks so that the authz session returns the given username
     * and the collaborator repository returns a collaborator for that username
     * with the given company IATA code.
     */
    private void setupAuthenticatedCollaborator(final String username, final String companyIata) {
        // Mock the authenticated session
        final SystemUser mockUser = mock(SystemUser.class);
        when(mockUser.username()).thenReturn(Username.valueOf(username));
        final eapli.framework.infrastructure.authz.application.UserSession mockSession =
                mock(eapli.framework.infrastructure.authz.application.UserSession.class);
        when(mockSession.authenticatedUser()).thenReturn(mockUser);
        when(authz.session()).thenReturn(Optional.of(mockSession));

        // Mock the collaborator with the given employer reference
        final Collaborator mockCollaborator = mock(Collaborator.class);
        when(mockCollaborator.systemUsername()).thenReturn(username);
        when(mockCollaborator.customerReferenceId()).thenReturn(companyIata);
        when(collaboratorRepo.findAll()).thenReturn(List.of(mockCollaborator));
    }

    /**
     * Creates a real Pilot instance for testing (using the actual constructor).
     */
    private Pilot createPilot(final String username, final String iataCode, final Long... modelIds) {
        final Set<Long> models = new HashSet<>(Arrays.asList(modelIds));
        return new Pilot(username, IataCode.valueOf(iataCode), models);
    }

    // -------------------------------------------------------------------------
    // Test cases
    // -------------------------------------------------------------------------

    /**
     * Verifies that the controller enforces the required role via
     * AuthorizationService. If the user lacks the AIR_TRANSPORT_COMPANY_COLLABORATOR
     * role, an exception is thrown and no repository interaction occurs.
     */
    @Test
    void ensureRequiresAuthorizationRole() {
        // Arrange
        doThrow(new IllegalStateException("Access Denied"))
                .when(authz).ensureAuthenticatedUserHasAnyOf(AlSafeRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR);

        // Act & Assert
        assertThrows(IllegalStateException.class, () -> controller.listPilotRoster());

        // Verify no repository interaction happened (security-first)
        verifyNoInteractions(pilotRepo, collaboratorRepo);
    }

    /**
     * Verifies that the controller fails gracefully when there is no
     * authenticated session (user not logged in).
     */
    @Test
    void ensureFailsWhenNoAuthenticatedSession() {
        // Arrange
        when(authz.session()).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(IllegalStateException.class, () -> controller.listPilotRoster());

        // Verify — authorization was checked but no repository was queried
        verify(authz).ensureAuthenticatedUserHasAnyOf(AlSafeRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR);
        verifyNoInteractions(pilotRepo);
    }

    /**
     * Verifies that the controller throws an exception when the authenticated
     * user has no corresponding Collaborator record.
     */
    @Test
    void ensureFailsWhenCollaboratorNotFound() {
        // Arrange — session exists but no collaborator matches
        final SystemUser mockUser = mock(SystemUser.class);
        when(mockUser.username()).thenReturn(Username.valueOf("unknown_user"));
        final eapli.framework.infrastructure.authz.application.UserSession mockSession =
                mock(eapli.framework.infrastructure.authz.application.UserSession.class);
        when(mockSession.authenticatedUser()).thenReturn(mockUser);
        when(authz.session()).thenReturn(Optional.of(mockSession));
        when(collaboratorRepo.findAll()).thenReturn(Collections.emptyList());

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> controller.listPilotRoster());

        // Verify — the pilot repository was never queried
        verifyNoInteractions(pilotRepo);
    }

    /**
     * Verifies that the controller returns an empty collection when the
     * company has no pilots registered — a valid scenario, not an error.
     */
    @Test
    void ensureReturnsEmptyWhenNoPilots() {
        // Arrange
        setupAuthenticatedCollaborator("collab1", "TP");
        when(pilotRepo.findByCompanyIataCode(IataCode.valueOf("TP")))
                .thenReturn(Collections.emptyList());

        // Act
        final Iterable<PilotDTO> result = controller.listPilotRoster();

        // Assert
        assertNotNull(result);
        assertFalse(result.iterator().hasNext());
        verify(pilotRepo).findByCompanyIataCode(IataCode.valueOf("TP"));
    }

    /**
     * Verifies the normal flow: authenticated collaborator's company
     * has pilots, and they are returned as DTOs with correct data.
     */
    @Test
    void ensureReturnsPilotsForCompany() {
        // Arrange
        setupAuthenticatedCollaborator("collab_tp", "TP");

        final Pilot pilot1 = createPilot("pilot1", "TP", 1L, 2L);
        final Pilot pilot2 = createPilot("pilot2", "TP", 3L);
        when(pilotRepo.findByCompanyIataCode(IataCode.valueOf("TP")))
                .thenReturn(List.of(pilot1, pilot2));

        // Act
        final Iterable<PilotDTO> result = controller.listPilotRoster();

        // Assert
        assertNotNull(result);
        final List<PilotDTO> dtos = new ArrayList<>();
        result.forEach(dtos::add);
        assertEquals(2, dtos.size());

        // Verify DTO content
        assertEquals("pilot1", dtos.get(0).systemUsername);
        assertEquals("TP", dtos.get(0).companyIataCode);
        assertEquals(2, dtos.get(0).certifiedModelsCount);
        assertTrue(dtos.get(0).active);

        assertEquals("pilot2", dtos.get(1).systemUsername);
        assertEquals("TP", dtos.get(1).companyIataCode);
        assertEquals(1, dtos.get(1).certifiedModelsCount);
        assertTrue(dtos.get(1).active);

        // Verify the repository was queried with the correct Value Object
        verify(pilotRepo).findByCompanyIataCode(IataCode.valueOf("TP"));
    }

    /**
     * Verifies that the controller only returns pilots for the collaborator's
     * own company — cross-company isolation is enforced by the repository query.
     */
    @Test
    void ensureOnlyReturnsPilotsForCollaboratorCompany() {
        // Arrange — collaborator belongs to "BA" (British Airways)
        setupAuthenticatedCollaborator("collab_ba", "BA");

        final Pilot baPilot = createPilot("ba_pilot", "BA", 1L);
        when(pilotRepo.findByCompanyIataCode(IataCode.valueOf("BA")))
                .thenReturn(List.of(baPilot));

        // Act
        final Iterable<PilotDTO> result = controller.listPilotRoster();

        // Assert — only BA pilots are returned
        final List<PilotDTO> dtos = new ArrayList<>();
        result.forEach(dtos::add);
        assertEquals(1, dtos.size());
        assertEquals("BA", dtos.get(0).companyIataCode);

        // Verify the query was for "BA", not any other company
        verify(pilotRepo).findByCompanyIataCode(IataCode.valueOf("BA"));
        verify(pilotRepo, never()).findByCompanyIataCode(IataCode.valueOf("TP"));
    }

    /**
     * Verifies that the DTO toString() representation is correctly formatted,
     * which is useful for UI display in the console application.
     */
    @Test
    void ensureDTOToStringIsCorrectlyFormatted() {
        // Arrange
        setupAuthenticatedCollaborator("collab_lh", "LH");

        final Pilot pilot = createPilot("lh_pilot", "LH", 1L, 2L, 3L);
        when(pilotRepo.findByCompanyIataCode(IataCode.valueOf("LH")))
                .thenReturn(List.of(pilot));

        // Act
        final Iterable<PilotDTO> result = controller.listPilotRoster();

        // Assert
        final PilotDTO dto = result.iterator().next();
        final String expected = "lh_pilot | Company: LH | Certifications: 3 | Active";
        assertEquals(expected, dto.toString());
    }

    /**
     * Verifies that the authorization check is the FIRST action executed —
     * security is enforced before any business logic.
     */
    @Test
    void ensureAuthorizationIsCheckedFirst() {
        // Arrange
        doThrow(new IllegalStateException("Unauthorized"))
                .when(authz).ensureAuthenticatedUserHasAnyOf(AlSafeRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR);

        // Act & Assert
        assertThrows(IllegalStateException.class, () -> controller.listPilotRoster());

        // Verify — auth was checked, session was NOT accessed (security-first ordering)
        verify(authz).ensureAuthenticatedUserHasAnyOf(AlSafeRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR);
        verify(authz, never()).session();
    }
}
