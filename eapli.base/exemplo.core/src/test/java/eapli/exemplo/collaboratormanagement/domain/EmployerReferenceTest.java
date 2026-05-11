package eapli.exemplo.collaboratormanagement.domain;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class EmployerReferenceTest {

    @Test
    public void ensureEmployerReferenceIdCannotBeNull() {
        assertThrows(IllegalArgumentException.class, () ->
                new EmployerReference(null, CustomerType.AIR_TRANSPORT_COMPANY));
    }

    @Test
    public void ensureEmployerReferenceTypeCannotBeNull() {
        assertThrows(IllegalArgumentException.class, () ->
                new EmployerReference("TAP", null));
    }

    @Test
    public void ensureEmployerReferenceIsCreatedSuccessfully() {
        EmployerReference ref = new EmployerReference("TAP", CustomerType.AIR_TRANSPORT_COMPANY);
        assertNotNull(ref);
    }
}