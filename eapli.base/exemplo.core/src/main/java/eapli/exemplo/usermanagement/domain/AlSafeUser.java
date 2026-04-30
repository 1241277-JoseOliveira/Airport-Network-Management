package eapli.exemplo.usermanagement.domain;

import eapli.framework.domain.model.AggregateRoot;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToOne;

@Entity
public class AlSafeUser implements AggregateRoot<String> {

    @Id
    private String email;

    @OneToOne(cascade = CascadeType.ALL)
    private SystemUser systemUser;

    @Column(nullable = false)
    private String phoneNumber;

    protected AlSafeUser() {
        // Construtor vazio exigido pelo JPA
    }

    public AlSafeUser(SystemUser systemUser, String phoneNumber) {
        if (systemUser == null || phoneNumber == null || phoneNumber.trim().isEmpty()) {
            throw new IllegalArgumentException("Dados do utilizador e telefone são obrigatórios.");
        }
        this.systemUser = systemUser;
        this.email = systemUser.email().toString();
        this.phoneNumber = phoneNumber;
    }

    public SystemUser user() { return this.systemUser; }
    public String phoneNumber() { return this.phoneNumber; }

    @Override
    public boolean sameAs(Object other) {
        if (!(other instanceof AlSafeUser)) return false;
        return this.email.equals(((AlSafeUser) other).email);
    }

    @Override
    public String identity() {
        return this.email;
    }
}