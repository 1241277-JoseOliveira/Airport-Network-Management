package eapli.exemplo.collaboratormanagement.application;

import eapli.exemplo.collaboratormanagement.domain.Collaborator;
import eapli.exemplo.collaboratormanagement.domain.CustomerType;
import eapli.exemplo.collaboratormanagement.domain.EmployerReference;
import eapli.exemplo.collaboratormanagement.domain.Position;
import eapli.exemplo.collaboratormanagement.domain.SecurityClearance;
import eapli.exemplo.collaboratormanagement.dto.CustomerDTO;
import eapli.exemplo.collaboratormanagement.repositories.CollaboratorRepository;
import eapli.exemplo.usermanagement.domain.AlSafeRoles;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;
import eapli.framework.infrastructure.authz.domain.model.Username;
import eapli.framework.infrastructure.authz.domain.repositories.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DeactivateCustomerCollaboratorControllerTest {

    @Mock
    private AuthorizationService authz;

    @Mock
    private CollaboratorRepository repository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private SystemUser systemUser;

    private DeactivateCustomerCollaboratorController controller;
    private Collaborator collaborator;
    private CustomerDTO customer;

    @BeforeEach
    void setUp() {
        controller = new DeactivateCustomerCollaboratorController(authz, repository, userRepository);
        collaborator = new Collaborator(
                "atc1",
                new EmployerReference("TAP", CustomerType.AIR_TRANSPORT_COMPANY),
                new Position("Operations"),
                new SecurityClearance(LocalDate.now().plusYears(1)));
        customer = new CustomerDTO("TAP");
    }

    @Test
    void ensureCustomersWithActiveCollaboratorsRequiresAuthorization() {
        when(repository.findCustomersWithActiveCollaborators()).thenReturn(java.util.List.of());

        controller.customersWithActiveCollaborators();

        verify(authz).ensureAuthenticatedUserHasAnyOf(AlSafeRoles.BACKOFFICE_OPERATOR, AlSafeRoles.ADMIN);
    }

    @Test
    void ensureDeactivateCollaboratorSucceeds() {
        when(repository.findActiveByUsernameAndCustomer("atc1", "TAP")).thenReturn(Optional.of(collaborator));
        when(repository.save(collaborator)).thenReturn(collaborator);
        when(userRepository.ofIdentity(Username.valueOf("atc1"))).thenReturn(Optional.of(systemUser));
        when(systemUser.isActive()).thenReturn(true);

        assertTrue(collaborator.isActive());
        final Collaborator result = controller.deactivateCollaborator(customer, "atc1");

        assertFalse(result.isActive());
        verify(repository).save(collaborator);
        verify(systemUser).deactivate(any());
        verify(userRepository).save(systemUser);
    }

    @Test
    void ensureDeactivateFailsWhenCollaboratorNotFound() {
        when(repository.findActiveByUsernameAndCustomer("atc1", "TAP")).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> controller.deactivateCollaborator(customer, "atc1"));

        verify(repository, never()).save(any());
    }

    @Test
    void ensureDeactivateCollaboratorRequiresAuthorization() {
        when(repository.findActiveByUsernameAndCustomer("atc1", "TAP")).thenReturn(Optional.of(collaborator));
        when(repository.save(collaborator)).thenReturn(collaborator);
        when(userRepository.ofIdentity(Username.valueOf("atc1"))).thenReturn(Optional.empty());

        controller.deactivateCollaborator(customer, "atc1");

        verify(authz, times(1)).ensureAuthenticatedUserHasAnyOf(AlSafeRoles.BACKOFFICE_OPERATOR, AlSafeRoles.ADMIN);
    }
}
