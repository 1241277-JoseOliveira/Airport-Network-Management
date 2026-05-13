package eapli.exemplo.collaboratormanagement.domain;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class SecurityClearanceTest {

    @Test
    void ensureClearanceDateCannotBeNull() {
        assertThrows(IllegalArgumentException.class, () -> new SecurityClearance(null));
    }
}