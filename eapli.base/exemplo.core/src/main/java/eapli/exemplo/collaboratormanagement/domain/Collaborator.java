package eapli.exemplo.collaboratormanagement.domain;

import eapli.framework.domain.model.AggregateRoot;
import jakarta.persistence.*;

@Entity
public class Collaborator implements AggregateRoot<Long> {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    // A ligação ao SystemUser da framework EAPLI
    @Column(nullable = false, unique = true)
    private String systemUsername;

    @Embedded
    private EmployerReference employer;

    @Embedded
    private Position position;

    @Embedded
    private SecurityClearance clearance;

    // Para o Active, podemos usar um booleano simples mapeado,
    // ou um Enum se o teu professor preferir. Vamos manter simples e eficaz:
    private boolean isActive;

    protected Collaborator() {
        // Construtor vazio para o JPA
    }

    public Collaborator(String systemUsername, EmployerReference employer,
                        Position position, SecurityClearance clearance) {
        if (systemUsername == null || employer == null || position == null || clearance == null) {
            throw new IllegalArgumentException("Todos os dados do Colaborador são obrigatórios.");
        }
        this.systemUsername = systemUsername;
        this.employer = employer;
        this.position = position;
        this.clearance = clearance;
        this.isActive = true; // Por defeito, um colaborador novo está ativo
    }

    public void deactivate() {
        if (!this.isActive) {
            throw new IllegalStateException("O colaborador já se encontra inativo.");
        }
        this.isActive = false;
    }

    public boolean isActive() {
        return this.isActive;
    }

    public String systemUsername() {
        return this.systemUsername;
    }

    public String customerReferenceId() {
        return this.employer.referenceId();
    }

    public String positionTitle() {
        return this.position.title();
    }

    @Override
    public boolean sameAs(Object other) {
        if (!(other instanceof Collaborator)) return false;
        Collaborator that = (Collaborator) other;
        return this.systemUsername.equals(that.systemUsername);
    }

    @Override
    public Long identity() { return this.id; }
}