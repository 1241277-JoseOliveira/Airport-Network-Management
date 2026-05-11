package eapli.exemplo.collaboratormanagement.domain;

import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;

public class SecurityClearanceTest {

    @Test
    public void ensureClearanceCannotBeNull() {
        assertThrows(IllegalArgumentException.class, () -> new SecurityClearance(null));
    }

    @Test
    public void ensureClearanceCannotBeInThePast() {
        // Tenta criar com a data de ontem
        LocalDate pastDate = LocalDate.now().minusDays(1);
        assertThrows(IllegalArgumentException.class, () -> new SecurityClearance(pastDate));
    }

    @Test
    public void ensureClearanceIsCreatedSuccessfully() {
        // Tenta criar com a data de amanhã
        LocalDate futureDate = LocalDate.now().plusDays(1);
        SecurityClearance clearance = new SecurityClearance(futureDate);
        assertNotNull(clearance);
    }
}