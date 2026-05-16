package eapli.exemplo.collaboratormanagement.application;

import eapli.exemplo.collaboratormanagement.domain.Collaborator;
import eapli.exemplo.collaboratormanagement.repositories.CollaboratorRepository;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class DisableCustomerCollaboratorControllerTest {

    @Mock
    private AuthorizationService authz;
    @Mock
    private CollaboratorRepository repository;

    private DisableCustomerCollaboratorController controller;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        controller = new DisableCustomerCollaboratorController(authz, repository);
    }

    @Test
    void ensureDisableCollaboratorSuccessfully() {
        Long collaboratorId = 1L;
        String customerId = "CUSTOMER1";

        Collaborator collaborator = mock(Collaborator.class);

        when(collaborator.identity()).thenReturn(collaboratorId);
        when(collaborator.customerReferenceId()).thenReturn(customerId);

        when(repository.findAll()).thenReturn(List.of(collaborator));

        Map.Entry<String, Boolean> result = controller.DisableCollaborator(collaboratorId, customerId);

        assertTrue(result.getValue());
    }

    @Test
    void ensureReturnNoCollaboratorsAvailable() {
        when(repository.findAll()).thenReturn(Collections.emptyList());
        Map.Entry<String, Boolean> result = controller.DisableCollaborator(1L, "CUSTOMER1");

        assertFalse(result.getValue());
    }

    @Test
    void ensureReturnCollaboratorDoesNotExist() {
        Collaborator collaborator = mock(Collaborator.class);

        when(collaborator.identity()).thenReturn(2L);
        when(repository.findAll()).thenReturn(List.of(collaborator));

        Map.Entry<String, Boolean> result = controller.DisableCollaborator(1L, "CUSTOMER1");

        assertFalse(result.getValue());
    }

    @Test
    void ensureReturnCustomerDoesNotOwnCollaborator() {
        Long collaboratorId = 1L;

        Collaborator collaborator = mock(Collaborator.class);

        when(collaborator.identity()).thenReturn(collaboratorId);
        when(collaborator.customerReferenceId()).thenReturn("OTHER_CUSTOMER");

        when(repository.findAll()).thenReturn(List.of(collaborator));

        Map.Entry<String, Boolean> result = controller.DisableCollaborator(collaboratorId, "CUSTOMER1");

        assertFalse(result.getValue());
    }
}