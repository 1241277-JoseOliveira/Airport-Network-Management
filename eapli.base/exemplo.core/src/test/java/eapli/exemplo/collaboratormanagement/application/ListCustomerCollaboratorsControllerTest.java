package eapli.exemplo.collaboratormanagement.application;

import eapli.exemplo.collaboratormanagement.dto.CollaboratorDTO;
import eapli.exemplo.collaboratormanagement.dto.CustomerDTO;
import eapli.exemplo.collaboratormanagement.repositories.CollaboratorRepository;
import eapli.exemplo.usermanagement.domain.AlSafeRoles;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.exceptions.UnauthorizedException;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;
import eapli.framework.infrastructure.authz.domain.repositories.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ListCustomerCollaboratorsControllerTest {

    @Mock
    private AuthorizationService authz;

    @Mock
    private CollaboratorRepository repository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private SystemUser systemUser;

    private ListCustomerCollaboratorsController controller;

    @BeforeEach
    void setUp() {
        controller = new ListCustomerCollaboratorsController(authz, repository, userRepository);
    }

    @Test
    void ensureCanGetCustomers() {
        final List<CustomerDTO> customers = List.of(new CustomerDTO("TAP"), new CustomerDTO("NAV"));
        when(repository.findCustomersWithCollaborators()).thenReturn(customers);

        final Iterable<CustomerDTO> result = controller.customers();

        verify(authz).ensureAuthenticatedUserHasAnyOf(AlSafeRoles.BACKOFFICE_OPERATOR, AlSafeRoles.ADMIN);
        verify(repository).findCustomersWithCollaborators();
        assertIterableEquals(customers, result);
    }

    @Test
    void ensureCustomersReturnsEmptyWhenNoCustomers() {
        when(repository.findCustomersWithCollaborators()).thenReturn(new ArrayList<>());

        final Iterable<CustomerDTO> result = controller.customers();

        assertFalse(result.iterator().hasNext());
    }

    @Test
    void ensureCustomersRequiresAuthorization() {
        doThrow(new UnauthorizedException("denied", systemUser, AlSafeRoles.BACKOFFICE_OPERATOR))
                .when(authz).ensureAuthenticatedUserHasAnyOf(AlSafeRoles.BACKOFFICE_OPERATOR, AlSafeRoles.ADMIN);

        assertThrows(UnauthorizedException.class, () -> controller.customers());
        verify(repository, never()).findCustomersWithCollaborators();
    }

    @Test
    void ensureCanGetCollaboratorsOfCustomer() {
        final CustomerDTO customer = new CustomerDTO("TAP");
        final List<CollaboratorDTO> collaborators = List.of(
                new CollaboratorDTO("atc1", "Operations", "atc1@tap.pt", "910000000"));
        when(repository.activeCollaboratorsOfCustomer("TAP")).thenReturn(collaborators);

        final Iterable<CollaboratorDTO> result = controller.collaboratorsOfCustomer(customer);

        verify(authz).ensureAuthenticatedUserHasAnyOf(AlSafeRoles.BACKOFFICE_OPERATOR, AlSafeRoles.ADMIN);
        verify(repository).activeCollaboratorsOfCustomer("TAP");
        assertIterableEquals(collaborators, result);
    }

    @Test
    void ensureCollaboratorsOfCustomerReturnsEmptyWhenNoneActive() {
        final CustomerDTO customer = new CustomerDTO("TAP");
        when(repository.activeCollaboratorsOfCustomer("TAP")).thenReturn(new ArrayList<>());

        final Iterable<CollaboratorDTO> result = controller.collaboratorsOfCustomer(customer);

        assertFalse(result.iterator().hasNext());
    }

    @Test
    void ensureCollaboratorsOfCustomerUsesCustomerReferenceId() {
        final CustomerDTO customer = new CustomerDTO("CUSTOMER-XYZ");
        when(repository.activeCollaboratorsOfCustomer("CUSTOMER-XYZ")).thenReturn(List.of());

        controller.collaboratorsOfCustomer(customer);

        verify(repository).activeCollaboratorsOfCustomer("CUSTOMER-XYZ");
        verify(repository, never()).activeCollaboratorsOfCustomer("TAP");
    }

    @Test
    void ensureCollaboratorsOfCustomerRequiresAuthorization() {
        final CustomerDTO customer = new CustomerDTO("TAP");
        doThrow(new UnauthorizedException("denied", systemUser, AlSafeRoles.BACKOFFICE_OPERATOR))
                .when(authz).ensureAuthenticatedUserHasAnyOf(AlSafeRoles.BACKOFFICE_OPERATOR, AlSafeRoles.ADMIN);

        assertThrows(UnauthorizedException.class, () -> controller.collaboratorsOfCustomer(customer));
        verify(repository, never()).activeCollaboratorsOfCustomer(anyString());
    }

    @Test
    void ensureCollaboratorsFilteringIsDelegatedToRepository() {
        final CustomerDTO customer = new CustomerDTO("TAP");
        when(repository.activeCollaboratorsOfCustomer("TAP")).thenReturn(List.of());

        controller.collaboratorsOfCustomer(customer);

        verify(repository).activeCollaboratorsOfCustomer("TAP");
        verifyNoInteractions(userRepository);
    }
}
