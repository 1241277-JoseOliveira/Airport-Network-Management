package eapli.exemplo.collaboratormanagement.domain;

import eapli.framework.domain.model.ValueObject;
import jakarta.persistence.Embeddable;
import java.time.LocalDate;

@Embeddable
public class SecurityClearance implements ValueObject {
    private LocalDate expirationDate;

    protected SecurityClearance() {}

    public SecurityClearance(LocalDate expirationDate) {
        if (expirationDate == null || expirationDate.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("A Security Clearance tem de ter uma data futura válida.");
        }
        this.expirationDate = expirationDate;
    }
}