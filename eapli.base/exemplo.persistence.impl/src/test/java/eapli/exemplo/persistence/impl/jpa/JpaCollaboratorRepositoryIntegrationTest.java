package eapli.exemplo.persistence.impl.jpa;

import eapli.exemplo.collaboratormanagement.domain.Collaborator;
import eapli.exemplo.collaboratormanagement.domain.CustomerType;
import eapli.exemplo.collaboratormanagement.domain.EmployerReference;
import eapli.exemplo.collaboratormanagement.domain.Position;
import eapli.exemplo.collaboratormanagement.domain.SecurityClearance;
import eapli.exemplo.collaboratormanagement.dto.CollaboratorDTO;
import eapli.exemplo.collaboratormanagement.dto.CustomerDTO;
import eapli.exemplo.usermanagement.domain.AlSafeRoles;
import eapli.exemplo.usermanagement.domain.UserBuilderHelper;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;
import eapli.framework.infrastructure.authz.domain.repositories.UserRepository;
import eapli.framework.infrastructure.authz.repositories.impl.jpa.JpaAutoTxUserRepository;
import eapli.framework.time.util.CurrentTimeCalendars;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * US062 — JPA integration tests for {@link JpaCollaboratorRepository} JPQL filtering.
 */
class JpaCollaboratorRepositoryIntegrationTest extends JpaIntegrationTestSupport {

    private JpaCollaboratorRepository collaboratorRepository;
    private UserRepository userRepository;

    @BeforeEach
    void setUp() {
        final var tx = transactionalContext();
        collaboratorRepository = new JpaCollaboratorRepository(tx);
        userRepository = new JpaAutoTxUserRepository(tx);
        clearCollaboratorsAndUsers(collaboratorRepository, userRepository);
        beginTransaction();
    }

    @AfterEach
    void tearDown() {
        rollback();
    }

    @Test
    void ensureActiveCollaboratorsExcludesInactiveCollaborator() {
        registerUser("active1");
        registerUser("inactive1");

        collaboratorRepository.save(activeCollaborator("active1", "TAP"));
        final Collaborator disabled = activeCollaborator("inactive1", "TAP");
        disabled.toggleActive(false);
        collaboratorRepository.save(disabled);
        commit();

        beginTransaction();
        final List<CollaboratorDTO> result = toList(collaboratorRepository.activeCollaboratorsOfCustomer("TAP"));

        assertEquals(1, result.size());
        assertEquals("active1", result.get(0).systemUsername);
    }

    @Test
    void ensureActiveCollaboratorsExcludesDeactivatedSystemUser() {
        registerUser("activeUser");
        final SystemUser deactivated = registerUser("deactivatedUser");
        deactivated.deactivate(CurrentTimeCalendars.now());
        userRepository.save(deactivated);

        collaboratorRepository.save(activeCollaborator("activeUser", "TAP"));
        collaboratorRepository.save(activeCollaborator("deactivatedUser", "TAP"));
        commit();

        beginTransaction();
        final List<CollaboratorDTO> result = toList(collaboratorRepository.activeCollaboratorsOfCustomer("TAP"));

        assertEquals(1, result.size());
        assertEquals("activeUser", result.get(0).systemUsername);
    }

    @Test
    void ensureActiveCollaboratorsFiltersByCustomer() {
        registerUser("tapUser");
        registerUser("navUser");

        collaboratorRepository.save(activeCollaborator("tapUser", "TAP"));
        collaboratorRepository.save(activeCollaborator("navUser", "NAV"));
        commit();

        beginTransaction();
        final List<CollaboratorDTO> tap = toList(collaboratorRepository.activeCollaboratorsOfCustomer("TAP"));
        final List<CollaboratorDTO> nav = toList(collaboratorRepository.activeCollaboratorsOfCustomer("NAV"));

        assertEquals(1, tap.size());
        assertEquals("tapUser", tap.get(0).systemUsername);
        assertEquals(1, nav.size());
        assertEquals("navUser", nav.get(0).systemUsername);
    }

    @Test
    void ensureFindCustomersWithCollaboratorsReturnsDistinctCustomers() {
        registerUser("u1");
        registerUser("u2");
        registerUser("u3");

        collaboratorRepository.save(activeCollaborator("u1", "TAP"));
        collaboratorRepository.save(activeCollaborator("u2", "TAP"));
        collaboratorRepository.save(activeCollaborator("u3", "NAV"));
        commit();

        beginTransaction();
        final List<CustomerDTO> customers = toCustomerList(collaboratorRepository.findCustomersWithCollaborators());

        assertEquals(2, customers.size());
        assertTrue(customers.stream().anyMatch(c -> "TAP".equals(c.referenceId)));
        assertTrue(customers.stream().anyMatch(c -> "NAV".equals(c.referenceId)));
    }

    @Test
    void ensureFindCustomersWithActiveCollaboratorsExcludesFullyInactiveCustomer() {
        registerUser("activeUser");
        registerUser("inactiveUser");

        collaboratorRepository.save(activeCollaborator("activeUser", "TAP"));
        final Collaborator inactive = activeCollaborator("inactiveUser", "NAV");
        inactive.toggleActive(false);
        collaboratorRepository.save(inactive);
        commit();

        beginTransaction();
        final List<CustomerDTO> customers =
                toCustomerList(collaboratorRepository.findCustomersWithActiveCollaborators());

        assertEquals(1, customers.size());
        assertEquals("TAP", customers.get(0).referenceId);
    }

    private SystemUser registerUser(final String username) {
        final SystemUser user = UserBuilderHelper.builder()
                .withUsername(username)
                .withPassword("Password1")
                .withName("Test", "User")
                .withEmail(username + "@alsafe.com")
                .withRoles(AlSafeRoles.BACKOFFICE_OPERATOR)
                .build();
        return userRepository.save(user);
    }

    private static Collaborator activeCollaborator(final String username, final String customerId) {
        return new Collaborator(
                username,
                new EmployerReference(customerId, CustomerType.AIR_TRANSPORT_COMPANY),
                new Position("Operations"),
                new SecurityClearance(LocalDate.now().plusYears(1)),
                username + "@example.com",
                "910000000");
    }

    private static List<CollaboratorDTO> toList(final Iterable<CollaboratorDTO> iterable) {
        final List<CollaboratorDTO> list = new ArrayList<>();
        iterable.forEach(list::add);
        return list;
    }

    private static List<CustomerDTO> toCustomerList(final Iterable<CustomerDTO> iterable) {
        final List<CustomerDTO> list = new ArrayList<>();
        iterable.forEach(list::add);
        return list;
    }
}
