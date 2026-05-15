package eapli.exemplo.collaboratormanagement.application;

import eapli.exemplo.collaboratormanagement.domain.Collaborator;
import eapli.exemplo.collaboratormanagement.domain.CustomerType;
import eapli.exemplo.collaboratormanagement.domain.EmployerReference;
import eapli.exemplo.collaboratormanagement.domain.Position;
import eapli.exemplo.collaboratormanagement.domain.SecurityClearance;
import eapli.exemplo.collaboratormanagement.dto.CustomerDTO;
import eapli.exemplo.usermanagement.domain.AlSafeRoles;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;
import eapli.framework.infrastructure.authz.domain.model.Username;
import eapli.framework.infrastructure.authz.domain.repositories.UserRepository;
import eapli.exemplo.collaboratormanagement.repositories.CollaboratorRepository;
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
class EditCustomerCollaboratorControllerTest {

    @Mock
    private AuthorizationService authz;
    @Mock
    private CollaboratorRepository repository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private SystemUser systemUser;

    private EditCustomerCollaboratorController controller;
    private Collaborator collaborator;
    private CustomerDTO customer;

    @BeforeEach
    void setUp() {
        controller = new EditCustomerCollaboratorController(authz, repository, userRepository);
        collaborator = new Collaborator(
                "atc1",
                new EmployerReference("TAP", CustomerType.AIR_TRANSPORT_COMPANY),
                new Position("Operations"),
                new SecurityClearance(LocalDate.now().plusYears(1)),
                "old@tap.pt",
                "910000000");
        customer = new CustomerDTO("TAP");
    }

    @Test
    void ensureEditUpdatesEmailAndPhone() {
        when(repository.findActiveByUsernameAndCustomer("atc1", "TAP")).thenReturn(Optional.of(collaborator));
        when(repository.save(collaborator)).thenReturn(collaborator);
        when(userRepository.ofIdentity(Username.valueOf("atc1"))).thenReturn(Optional.of(systemUser));

        final Collaborator result = controller.editCollaboratorContact(
                customer, "atc1", "new@tap.pt", "920000000");

        assertEquals("new@tap.pt", result.email());
        assertEquals("920000000", result.phoneNumber());
        verify(repository).save(collaborator);
        verify(userRepository).save(systemUser);
    }

    @Test
    void ensureEditFailsWhenCollaboratorNotFound() {
        when(repository.findActiveByUsernameAndCustomer("atc1", "TAP")).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () ->
                controller.editCollaboratorContact(customer, "atc1", "new@tap.pt", "920000000"));
    }

    @Test
    void ensureEditRequiresAuthorization() {
        when(repository.findActiveByUsernameAndCustomer("atc1", "TAP")).thenReturn(Optional.of(collaborator));
        when(repository.save(collaborator)).thenReturn(collaborator);
        when(userRepository.ofIdentity(Username.valueOf("atc1"))).thenReturn(Optional.of(systemUser));

        controller.editCollaboratorContact(customer, "atc1", "new@tap.pt", "920000000");

        verify(authz).ensureAuthenticatedUserHasAnyOf(AlSafeRoles.BACKOFFICE_OPERATOR, AlSafeRoles.ADMIN);
    }
}
