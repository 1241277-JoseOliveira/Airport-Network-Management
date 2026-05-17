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
        mockEmployer = Mockito.mock(EmployerReference.class);
        mockPosition = Mockito.mock(Position.class);
        mockClearance = Mockito.mock(SecurityClearance.class);
    }

    @Test
    void ensureValidCollaboratorIsCreated() {
        Collaborator collab = new Collaborator("user123", mockEmployer, mockPosition, mockClearance,
                "user@example.com", "910000000");
        assertNotNull(collab);
        assertTrue(collab.isActive());
        assertEquals("user@example.com", collab.email());
    }

    @Test
    void ensureCanUpdateContactDetails() {
        Collaborator collab = new Collaborator("user123", mockEmployer, mockPosition, mockClearance,
                "old@example.com", "910000000");
        collab.updateContactDetails("new@example.com", "920000000");
        assertEquals("new@example.com", collab.email());
        assertEquals("920000000", collab.phoneNumber());
    }

    @Test
    void ensureCannotUpdateContactWithEmptyEmail() {
        Collaborator collab = new Collaborator("user123", mockEmployer, mockPosition, mockClearance,
                "old@example.com", "910000000");
        assertThrows(IllegalArgumentException.class,
                () -> collab.updateContactDetails("  ", "920000000"));
    }

    @Test
    void ensureSystemUsernameCannotBeNull() {
        assertThrows(IllegalArgumentException.class, () ->
                new Collaborator(null, mockEmployer, mockPosition, mockClearance,
                        "a@b.com", "910000000"));
    }

    @Test
    void ensureSameAsComparesSystemUsernameCorrectly() {
        Collaborator c1 = new Collaborator("user123", mockEmployer, mockPosition, mockClearance,
                "a@b.com", "910000000");
        Collaborator c2 = new Collaborator("user123", mockEmployer, mockPosition, mockClearance,
                "c@d.com", "920000000");
        Collaborator c3 = new Collaborator("user456", mockEmployer, mockPosition, mockClearance,
                "a@b.com", "910000000");

        assertTrue(c1.sameAs(c2));
        assertFalse(c1.sameAs(c3));
    }

    @Test
    void ensureCollaboratorCanBeDeactivated() {
        Collaborator collab = new Collaborator("user123", mockEmployer, mockPosition, mockClearance,
                "user@example.com", "910000000");
        collab.toggleActive(false);
        assertFalse(collab.isActive());
    }

    @Test
    void ensureInactiveCollaboratorCannotUpdateContact() {
        Collaborator collab = new Collaborator("user123", mockEmployer, mockPosition, mockClearance,
                "old@example.com", "910000000");
        collab.toggleActive(false);
        assertThrows(IllegalStateException.class,
                () -> collab.updateContactDetails("new@example.com", "920000000"));
    }

    @Test
    void ensureEmployerCannotBeNull() {
        assertThrows(IllegalArgumentException.class, () ->
                new Collaborator("user123", null, mockPosition, mockClearance,
                        "a@b.com", "910000000"));
    }
}
