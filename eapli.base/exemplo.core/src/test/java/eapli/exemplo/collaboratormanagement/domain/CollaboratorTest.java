package eapli.exemplo.collaboratormanagement.domain;

import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;

public class CollaboratorTest {

    private final EmployerReference validEmployer = new EmployerReference("TAP", CustomerType.AIR_TRANSPORT_COMPANY);
    private final Position validPosition = new Position("Piloto");
    private final SecurityClearance validClearance = new SecurityClearance(LocalDate.now().plusYears(1));
    private final String validUsername = "josesilva";

    @Test
    public void ensureCollaboratorMustHaveUsername() {
        assertThrows(IllegalArgumentException.class, () ->
                new Collaborator(null, validEmployer, validPosition, validClearance));
    }

    @Test
    public void ensureCollaboratorMustHaveEmployer() {
        assertThrows(IllegalArgumentException.class, () ->
                new Collaborator(validUsername, null, validPosition, validClearance));
    }

    @Test
    public void ensureCollaboratorMustHavePosition() {
        assertThrows(IllegalArgumentException.class, () ->
                new Collaborator(validUsername, validEmployer, null, validClearance));
    }

    @Test
    public void ensureCollaboratorMustHaveClearance() {
        assertThrows(IllegalArgumentException.class, () ->
                new Collaborator(validUsername, validEmployer, validPosition, null));
    }

    @Test
    public void ensureCollaboratorIsCreatedSuccessfully() {
        Collaborator colab = new Collaborator(validUsername, validEmployer, validPosition, validClearance);
        assertNotNull(colab);
    }

    @Test
    public void ensureSameAsWorksCorrectly() {
        Collaborator colab1 = new Collaborator("user1", validEmployer, validPosition, validClearance);
        Collaborator colab2 = new Collaborator("user1", validEmployer, new Position("Outra Cena"), validClearance);
        Collaborator colab3 = new Collaborator("user3", validEmployer, validPosition, validClearance);

        // Como a identidade do domínio é o systemUsername, o colab1 tem de ser igual ao colab2
        assertTrue(colab1.sameAs(colab2));
        assertFalse(colab1.sameAs(colab3));
    }
}