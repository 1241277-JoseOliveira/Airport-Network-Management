package eapli.exemplo.persistence.impl.jpa;

import eapli.exemplo.usermanagement.domain.AlSafeRoles;
import eapli.exemplo.usermanagement.domain.UserBuilderHelper;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;
import eapli.framework.infrastructure.authz.domain.repositories.UserRepository;
import eapli.framework.infrastructure.authz.repositories.impl.jpa.JpaAutoTxUserRepository;
import eapli.framework.time.util.CurrentTimeCalendars;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * US032 — JPA integration tests for user active/inactive persistence.
 */
class JpaUserRepositoryIntegrationTest extends JpaIntegrationTestSupport {

    private UserRepository userRepository;

    @BeforeEach
    void setUp() {
        userRepository = new JpaAutoTxUserRepository(transactionalContext());
        final var collaborators = new JpaCollaboratorRepository(transactionalContext());
        clearCollaboratorsAndUsers(collaborators, userRepository);
        beginTransaction();
    }

    @AfterEach
    void tearDown() {
        rollback();
    }

    @Test
    void ensureDeactivatedUserAppearsOnlyInInactiveList() {
        final SystemUser active = registerUser("activeUser");
        final SystemUser toDeactivate = registerUser("toDeactivate");
        toDeactivate.deactivate(CurrentTimeCalendars.now());
        userRepository.save(toDeactivate);
        commit();

        beginTransaction();
        final List<SystemUser> activeUsers = toList(userRepository.findByActive(true));
        final List<SystemUser> inactiveUsers = toList(userRepository.findByActive(false));

        assertTrue(activeUsers.stream().anyMatch(u -> u.identity().equals(active.identity())));
        assertFalse(activeUsers.stream().anyMatch(u -> u.identity().equals(toDeactivate.identity())));
        assertTrue(inactiveUsers.stream().anyMatch(u -> u.identity().equals(toDeactivate.identity())));
        assertFalse(toDeactivate.isActive());
    }

    @Test
    void ensureReactivatedUserAppearsInActiveList() {
        final SystemUser user = registerUser("reactivateMe");
        user.deactivate(CurrentTimeCalendars.now());
        userRepository.save(user);
        commit();

        beginTransaction();
        user.activate();
        userRepository.save(user);
        commit();

        beginTransaction();
        final List<SystemUser> activeUsers = toList(userRepository.findByActive(true));

        assertTrue(user.isActive());
        assertTrue(activeUsers.stream().anyMatch(u -> u.identity().equals(user.identity())));
    }

    @Test
    void ensureDeactivateDoesNotRemoveUserFromDatabase() {
        final SystemUser user = registerUser("persistedUser");
        final var identity = user.identity();
        user.deactivate(CurrentTimeCalendars.now());
        userRepository.save(user);
        commit();

        beginTransaction();
        final SystemUser found = userRepository.ofIdentity(identity).orElseThrow();

        assertFalse(found.isActive());
        assertEquals(identity, found.identity());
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

    private static List<SystemUser> toList(final Iterable<SystemUser> iterable) {
        final List<SystemUser> list = new ArrayList<>();
        iterable.forEach(list::add);
        return list;
    }
}
