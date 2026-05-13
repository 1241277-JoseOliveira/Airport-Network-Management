package eapli.exemplo.collaboratormanagement.domain;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class EmployerReferenceTest {

    @Test
    void ensureEmployerReferenceCannotBeNullOrEmpty() {
        assertThrows(IllegalArgumentException.class, () -> new EmployerReference(null, CustomerType.AIR_TRANSPORT_COMPANY));
        assertThrows(IllegalArgumentException.class, () -> new EmployerReference("   ", CustomerType.AIR_TRANSPORT_COMPANY));
    }

    @Test
    void ensureCustomerTypeCannotBeNull() {
        assertThrows(IllegalArgumentException.class, () -> new EmployerReference("TAP", null));
    }
}