package eapli.exemplo.collaboratormanagement.domain;

import eapli.framework.domain.model.AggregateRoot;
import eapli.exemplo.shared.domain.Active;
import jakarta.persistence.*;

@Entity
public class Collaborator implements AggregateRoot<Long> {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @Column(nullable = false, unique = true)
    private String systemUsername;

    @Embedded
    private EmployerReference employer;

    @Embedded
    private Position position;

    @Embedded
    private SecurityClearance clearance;

    @Embedded
    private CollaboratorContact contact;

    @Embedded
    private Active isActive;

    protected Collaborator() {
    }

    public Collaborator(final String systemUsername, final EmployerReference employer,
                        final Position position, final SecurityClearance clearance,
                        final String email, final String phoneNumber) {
        if (systemUsername == null || employer == null || position == null || clearance == null) {
            throw new IllegalArgumentException("Todos os dados do Colaborador são obrigatórios.");
        }
        this.systemUsername = systemUsername;
        this.employer = employer;
        this.position = position;
        this.clearance = clearance;
        this.contact = new CollaboratorContact(email, phoneNumber);
        this.isActive = Active.valueOf(true);
    }

    /**
     * US063 - only email and phone may be changed.
     */
    public void updateContactDetails(final String email, final String phoneNumber) {
        if (!isActive.isActive()) {
            throw new IllegalStateException("Não é possível editar um colaborador inativo.");
        }
        this.contact.update(email, phoneNumber);
    }

    public boolean isActive() {
        return isActive.isActive();
    }

    public String systemUsername() {
        return systemUsername;
    }

    public String customerReferenceId() {
        return employer.referenceId();
    }

    public String positionTitle() {
        return position.title();
    }

    public String email() {
        return contact.email();
    }

    public String phoneNumber() {
        return contact.phoneNumber();
    }

    public void toggleActive(boolean active) {isActive = Active.valueOf(active);}

    @Override
    public boolean sameAs(final Object other) {
        if (!(other instanceof Collaborator)) {
            return false;
        }
        final Collaborator that = (Collaborator) other;
        return this.systemUsername.equals(that.systemUsername);
    }

    @Override
    public Long identity() {
        return id;
    }
}
