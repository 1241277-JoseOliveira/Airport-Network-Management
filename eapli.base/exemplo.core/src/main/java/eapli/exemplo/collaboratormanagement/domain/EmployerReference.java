package eapli.exemplo.collaboratormanagement.domain;

import eapli.framework.domain.model.ValueObject;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

@Embeddable
public class EmployerReference implements ValueObject {
    private String referenceId; // O ID da companhia ou da área

    @jakarta.persistence.Convert(converter = CustomerTypeConverter.class)
    private CustomerType type;

    protected EmployerReference() {}

    public EmployerReference(String referenceId, CustomerType type) {
        if (referenceId == null || referenceId.trim().isEmpty() || type == null) {
            throw new IllegalArgumentException("ID do Empregador e Tipo são obrigatórios.");
        }
        this.referenceId = referenceId;
        this.type = type;
    }

    public String referenceId() {
        return this.referenceId;
    }

    public CustomerType type() {
        return this.type;
    }
}