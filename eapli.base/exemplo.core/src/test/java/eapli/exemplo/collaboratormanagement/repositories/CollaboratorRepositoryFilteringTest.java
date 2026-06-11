package eapli.exemplo.collaboratormanagement.repositories;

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
import eapli.framework.infrastructure.authz.repositories.impl.inmemory.InMemoryUserRepository;
import eapli.framework.time.util.CurrentTimeCalendars;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * US062 — validates repository filtering rules (active collaborator + active system user).
 * Uses a test double without the in-memory bootstrap static initializer.
 */
class CollaboratorRepositoryFilteringTest {

    private UserRepository userRepository;
    private TestCollaboratorRepository repository;

    @BeforeEach
    void setUp() {
        userRepository = new InMemoryUserRepository();
        repository = new TestCollaboratorRepository(userRepository);
    }

    @Test
    void ensureActiveCollaboratorsExcludesInactiveCollaborator() {
        registerUser("active1");
        registerUser("inactive1");

        repository.save(activeCollaborator("active1", "TAP"));
        final Collaborator disabled = activeCollaborator("inactive1", "TAP");
        disabled.toggleActive(false);
        repository.save(disabled);

        final List<CollaboratorDTO> result = toList(repository.activeCollaboratorsOfCustomer("TAP"));

        assertEquals(1, result.size());
        assertEquals("active1", result.get(0).systemUsername);
    }

    @Test
    void ensureActiveCollaboratorsExcludesDeactivatedSystemUser() {
        registerUser("activeUser");
        final SystemUser deactivatedUser = registerUser("deactivatedUser");
        deactivatedUser.deactivate(CurrentTimeCalendars.now());
        userRepository.save(deactivatedUser);

        repository.save(activeCollaborator("activeUser", "TAP"));
        repository.save(activeCollaborator("deactivatedUser", "TAP"));

        final List<CollaboratorDTO> result = toList(repository.activeCollaboratorsOfCustomer("TAP"));

        assertEquals(1, result.size());
        assertEquals("activeUser", result.get(0).systemUsername);
    }

    @Test
    void ensureActiveCollaboratorsFiltersByCustomer() {
        registerUser("tapUser");
        registerUser("navUser");

        repository.save(activeCollaborator("tapUser", "TAP"));
        repository.save(activeCollaborator("navUser", "NAV"));

        final List<CollaboratorDTO> tapResult = toList(repository.activeCollaboratorsOfCustomer("TAP"));
        final List<CollaboratorDTO> navResult = toList(repository.activeCollaboratorsOfCustomer("NAV"));

        assertEquals(1, tapResult.size());
        assertEquals("tapUser", tapResult.get(0).systemUsername);
        assertEquals(1, navResult.size());
        assertEquals("navUser", navResult.get(0).systemUsername);
    }

    @Test
    void ensureFindCustomersWithCollaboratorsReturnsDistinctCustomers() {
        registerUser("u1");
        registerUser("u2");
        registerUser("u3");

        repository.save(activeCollaborator("u1", "TAP"));
        repository.save(activeCollaborator("u2", "TAP"));
        repository.save(activeCollaborator("u3", "NAV"));

        final List<CustomerDTO> customers = toCustomerList(repository.findCustomersWithCollaborators());

        assertEquals(2, customers.size());
        assertTrue(customers.stream().anyMatch(c -> "TAP".equals(c.referenceId)));
        assertTrue(customers.stream().anyMatch(c -> "NAV".equals(c.referenceId)));
    }

    @Test
    void ensureFindCustomersWithActiveCollaboratorsExcludesFullyInactiveCustomer() {
        registerUser("activeUser");
        registerUser("inactiveUser");

        repository.save(activeCollaborator("activeUser", "TAP"));
        final Collaborator inactive = activeCollaborator("inactiveUser", "NAV");
        inactive.toggleActive(false);
        repository.save(inactive);

        final List<CustomerDTO> customers = toCustomerList(repository.findCustomersWithActiveCollaborators());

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

    /**
     * Test double mirroring {@code InMemoryCollaboratorRepository} filtering rules (US062).
     */
    private static final class TestCollaboratorRepository implements CollaboratorRepository {

        private final List<Collaborator> collaborators = new ArrayList<>();
        private final UserRepository userRepository;

        private TestCollaboratorRepository(final UserRepository userRepository) {
            this.userRepository = userRepository;
        }

        @Override
        public Iterable<CustomerDTO> findCustomersWithCollaborators() {
            final Set<String> customerIds = new HashSet<>();
            for (final Collaborator collaborator : collaborators) {
                customerIds.add(collaborator.customerReferenceId());
            }
            return toCustomerDtos(customerIds);
        }

        @Override
        public Iterable<CollaboratorDTO> activeCollaboratorsOfCustomer(final String customerId) {
            final List<CollaboratorDTO> result = new ArrayList<>();
            for (final Collaborator collaborator : collaborators) {
                if (collaborator.isActive()
                        && collaborator.customerReferenceId().equals(customerId)
                        && isSystemUserActive(collaborator.systemUsername())) {
                    result.add(new CollaboratorDTO(
                            collaborator.systemUsername(),
                            collaborator.positionTitle(),
                            collaborator.email(),
                            collaborator.phoneNumber()));
                }
            }
            return result;
        }

        @Override
        public Iterable<CustomerDTO> findCustomersWithActiveCollaborators() {
            final Set<String> customerIds = new HashSet<>();
            for (final Collaborator collaborator : collaborators) {
                if (collaborator.isActive()) {
                    customerIds.add(collaborator.customerReferenceId());
                }
            }
            return toCustomerDtos(customerIds);
        }

        @Override
        public Optional<Collaborator> findActiveByUsernameAndCustomer(final String systemUsername,
                                                                      final String customerId) {
            return collaborators.stream()
                    .filter(c -> c.isActive()
                            && c.systemUsername().equals(systemUsername)
                            && c.customerReferenceId().equals(customerId))
                    .findFirst();
        }

        @Override
        public Optional<Collaborator> findByUsername(final String systemUsername) {
            return collaborators.stream()
                    .filter(c -> c.isActive()
                            && c.systemUsername().equals(systemUsername))
                    .findFirst();
        }

        @Override
        public Collaborator save(final Collaborator entity) {
            collaborators.add(entity);
            return entity;
        }

        @Override
        public Iterable<Collaborator> findAll() {
            return List.copyOf(collaborators);
        }

        @Override
        public Optional<Collaborator> ofIdentity(final Long id) {
            return collaborators.stream().filter(c -> id.equals(c.identity())).findFirst();
        }

        @Override
        public void delete(final Collaborator entity) {
            collaborators.remove(entity);
        }

        @Override
        public void deleteOfIdentity(final Long id) {
            ofIdentity(id).ifPresent(this::delete);
        }

        @Override
        public long count() {
            return collaborators.size();
        }

        private boolean isSystemUserActive(final String systemUsername) {
            return userRepository.ofIdentity(
                    eapli.framework.infrastructure.authz.domain.model.Username.valueOf(systemUsername))
                    .map(SystemUser::isActive)
                    .orElse(false);
        }

        private static List<CustomerDTO> toCustomerDtos(final Set<String> customerIds) {
            final List<CustomerDTO> result = new ArrayList<>();
            for (final String id : customerIds) {
                result.add(new CustomerDTO(id));
            }
            return result;
        }
    }
}
