package eapli.exemplo.persistence.impl.inmemory;

import eapli.exemplo.collaboratormanagement.domain.Collaborator;
import eapli.exemplo.collaboratormanagement.dto.CollaboratorDTO;
import eapli.exemplo.collaboratormanagement.dto.CustomerDTO;
import eapli.exemplo.collaboratormanagement.repositories.CollaboratorRepository;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;
import eapli.framework.infrastructure.authz.domain.model.Username;
import eapli.framework.infrastructure.authz.domain.repositories.UserRepository;
import eapli.framework.infrastructure.repositories.impl.inmemory.InMemoryDomainRepository;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public class InMemoryCollaboratorRepository
        extends InMemoryDomainRepository<Collaborator, Long>
        implements CollaboratorRepository {

    private final UserRepository userRepository;

    public InMemoryCollaboratorRepository() {
        this(null);
    }

    public InMemoryCollaboratorRepository(final UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    static {
        InMemoryInitializer.init();
    }

    @Override
    public Iterable<CustomerDTO> findCustomersWithCollaborators() {
        final Set<String> customerIds = new HashSet<>();
        for (final Collaborator collaborator : findAll()) {
            customerIds.add(collaborator.customerReferenceId());
        }
        return toCustomerDtos(customerIds);
    }

    @Override
    public Iterable<CollaboratorDTO> activeCollaboratorsOfCustomer(final String customerId) {
        final List<CollaboratorDTO> result = new ArrayList<>();
        for (final Collaborator collaborator : findAll()) {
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

    private boolean isSystemUserActive(final String systemUsername) {
        if (userRepository == null) {
            return true;
        }
        final Optional<SystemUser> user = userRepository.ofIdentity(Username.valueOf(systemUsername));
        return user.isPresent() && user.get().isActive();
    }

    @Override
    public Iterable<CustomerDTO> findCustomersWithActiveCollaborators() {
        final Set<String> customerIds = new HashSet<>();
        for (final Collaborator collaborator : findAll()) {
            if (collaborator.isActive()) {
                customerIds.add(collaborator.customerReferenceId());
            }
        }
        return toCustomerDtos(customerIds);
    }

    @Override
    public Optional<Collaborator> findActiveByUsernameAndCustomer(final String systemUsername,
                                                                  final String customerId) {
        for (final Collaborator collaborator : findAll()) {
            if (collaborator.isActive()
                    && collaborator.systemUsername().equals(systemUsername)
                    && collaborator.customerReferenceId().equals(customerId)) {
                return Optional.of(collaborator);
            }
        }
        return Optional.empty();
    }

    @Override
    public Optional<Collaborator> findByUsername(final String systemUsername) {
        for (final Collaborator collaborator : findAll()) {
            if (collaborator.isActive()
                    && collaborator.systemUsername().equals(systemUsername)) {
                return Optional.of(collaborator);
            }
        }
        return Optional.empty();
    }

    private static List<CustomerDTO> toCustomerDtos(final Set<String> customerIds) {
        final List<CustomerDTO> result = new ArrayList<>();
        for (final String id : customerIds) {
            result.add(new CustomerDTO(id));
        }
        return result;
    }
}
