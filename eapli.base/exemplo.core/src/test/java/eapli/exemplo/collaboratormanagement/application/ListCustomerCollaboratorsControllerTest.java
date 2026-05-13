package eapli.exemplo.collaboratormanagement.application;

import eapli.exemplo.collaboratormanagement.dto.CollaboratorDTO;
import eapli.exemplo.collaboratormanagement.dto.CustomerDTO;
import eapli.exemplo.collaboratormanagement.repositories.CollaboratorRepository;
import eapli.exemplo.usermanagement.domain.AlSafeRoles;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;
import eapli.framework.infrastructure.authz.domain.model.Username;
import eapli.framework.infrastructure.authz.domain.repositories.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.ArrayList;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertIterableEquals;
import static org.mockito.Mockito.*;

public class ListCustomerCollaboratorsControllerTest {

    @Mock
    private AuthorizationService authzService;

    @Mock
    private CollaboratorRepository repository;

    @Mock
    private UserRepository userRepository;

    private ListCustomerCollaboratorsController controller;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        controller = new ListCustomerCollaboratorsController(authzService, repository, userRepository);
    }

    @Test
    public void ensureCanGetCustomers() {
        ArrayList<CustomerDTO> customers = new ArrayList<>();
        when(repository.findCustomersWithCollaborators()).thenReturn(customers);

        Iterable<CustomerDTO> result = controller.customers();

        verify(authzService, times(1)).ensureAuthenticatedUserHasAnyOf(AlSafeRoles.BACKOFFICE_OPERATOR, AlSafeRoles.ADMIN);
        verify(repository, times(1)).findCustomersWithCollaborators();
        assertIterableEquals(customers, result);
    }

    @Test
    public void ensureCanGetCollaboratorsOfCustomer() {
        CustomerDTO customer = new CustomerDTO("CUSTOMER123");
        ArrayList<CollaboratorDTO> collaborators = new ArrayList<>();
        when(repository.activeCollaboratorsOfCustomer("CUSTOMER123")).thenReturn(collaborators);

        Iterable<CollaboratorDTO> result = controller.collaboratorsOfCustomer(customer);

        verify(authzService, times(1)).ensureAuthenticatedUserHasAnyOf(AlSafeRoles.BACKOFFICE_OPERATOR, AlSafeRoles.ADMIN);
        verify(repository, times(1)).activeCollaboratorsOfCustomer("CUSTOMER123");
        assertIterableEquals(collaborators, result);
    }
}
