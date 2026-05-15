package eapli.exemplo.collaboratormanagement.domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import static org.junit.jupiter.api.Assertions.*;

public class CollaboratorTest {

    private EmployerReference mockEmployer;
    private Position mockPosition;
    private SecurityClearance mockClearance;

    @BeforeEach
    void setUp() {
        // Mockamos as dependências para focar o teste a 100% no Collaborator
        mockEmployer = Mockito.mock(EmployerReference.class);
        mockPosition = Mockito.mock(Position.class);
        mockClearance = Mockito.mock(SecurityClearance.class);
    }

    @Test
    void ensureValidCollaboratorIsCreated() {
        Collaborator collab = new Collaborator("user123", mockEmployer, mockPosition, mockClearance);
        assertNotNull(collab);
        assertTrue(collab.isActive());
    }

    @Test
    void ensureCanDeactivateActiveCollaborator() {
        Collaborator collab = new Collaborator("user123", mockEmployer, mockPosition, mockClearance);
        collab.deactivate();
        assertFalse(collab.isActive());
    }

    @Test
    void ensureCannotDeactivateTwice() {
        Collaborator collab = new Collaborator("user123", mockEmployer, mockPosition, mockClearance);
        collab.deactivate();
        assertThrows(IllegalStateException.class, collab::deactivate);
    }

    @Test
    void ensureSystemUsernameCannotBeNull() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                new Collaborator(null, mockEmployer, mockPosition, mockClearance));
        assertEquals("Todos os dados do Colaborador são obrigatórios.", ex.getMessage());
    }

    @Test
    void ensureEmployerCannotBeNull() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                new Collaborator("user123", null, mockPosition, mockClearance));
        assertEquals("Todos os dados do Colaborador são obrigatórios.", ex.getMessage());
    }

    @Test
    void ensurePositionCannotBeNull() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                new Collaborator("user123", mockEmployer, null, mockClearance));
        assertEquals("Todos os dados do Colaborador são obrigatórios.", ex.getMessage());
    }

    @Test
    void ensureClearanceCannotBeNull() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                new Collaborator("user123", mockEmployer, mockPosition, null));
        assertEquals("Todos os dados do Colaborador são obrigatórios.", ex.getMessage());
    }

    @Test
    void ensureSameAsComparesSystemUsernameCorrectly() {
        Collaborator c1 = new Collaborator("user123", mockEmployer, mockPosition, mockClearance);
        Collaborator c2 = new Collaborator("user123", mockEmployer, mockPosition, mockClearance);
        Collaborator c3 = new Collaborator("user456", mockEmployer, mockPosition, mockClearance);

        assertTrue(c1.sameAs(c1));
        assertTrue(c1.sameAs(c2), "Colaboradores com o mesmo username do sistema são a mesma entidade (sameAs true).");
        assertFalse(c1.sameAs(c3), "Colaboradores com usernames diferentes não devem ser a mesma entidade.");
        assertFalse(c1.sameAs(null));
        assertFalse(c1.sameAs(new Object()));
    }
}