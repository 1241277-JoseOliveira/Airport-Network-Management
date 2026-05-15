package eapli.exemplo.collaboratormanagement.domain;

import eapli.framework.domain.model.ValueObject;
import jakarta.persistence.Embeddable;

@Embeddable
public class Position implements ValueObject {
    private String title;

    protected Position() {} // Para o JPA

    public Position(String title) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("A posição (Position) não pode estar vazia.");
        }
        this.title = title;
    }

    public String title() {
        return this.title;
    }
}