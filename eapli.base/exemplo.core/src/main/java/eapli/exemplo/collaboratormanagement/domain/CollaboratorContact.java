package eapli.exemplo.collaboratormanagement.domain;

import eapli.framework.domain.model.ValueObject;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public class CollaboratorContact implements ValueObject {

    @Column(nullable = false)
    private String email;

    @Column(nullable = false)
    private String phoneNumber;

    protected CollaboratorContact() {
    }

    public CollaboratorContact(final String email, final String phoneNumber) {
        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("O email do colaborador é obrigatório.");
        }
        if (phoneNumber == null || phoneNumber.trim().isEmpty()) {
            throw new IllegalArgumentException("O número de telefone do colaborador é obrigatório.");
        }
        this.email = email.trim();
        this.phoneNumber = phoneNumber.trim();
    }

    public void update(final String email, final String phoneNumber) {
        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("O email do colaborador é obrigatório.");
        }
        if (phoneNumber == null || phoneNumber.trim().isEmpty()) {
            throw new IllegalArgumentException("O número de telefone do colaborador é obrigatório.");
        }
        this.email = email.trim();
        this.phoneNumber = phoneNumber.trim();
    }

    public String email() {
        return email;
    }

    public String phoneNumber() {
        return phoneNumber;
    }
}
