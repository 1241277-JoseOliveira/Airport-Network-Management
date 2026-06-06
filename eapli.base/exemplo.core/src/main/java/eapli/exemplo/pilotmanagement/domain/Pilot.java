package eapli.exemplo.pilotmanagement.domain;

import eapli.exemplo.companymanagement.domain.IataCode;
import eapli.framework.domain.model.AggregateRoot;
import eapli.framework.domain.model.DomainEntities;
import eapli.exemplo.shared.domain.Active;
import jakarta.persistence.*;
import java.util.HashSet;
import java.util.Set;

@Entity
public class Pilot implements AggregateRoot<Long> {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @Column(nullable = false, unique = true)
    private String systemUsername;

    @Embedded
    @AttributeOverride(name = "code", column = @Column(name = "company_iata_code"))
    private IataCode companyIataCode;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "PILOT_CERTIFIED_MODELS", joinColumns = @JoinColumn(name = "pilot_id"))
    @Column(name = "aircraft_model_id")
    private Set<Long> certifiedAircraftModels = new HashSet<>();

    @Embedded
    private Active active;

    protected Pilot() {
        // for ORM only
    }

    public Pilot(final String systemUsername, final IataCode companyIataCode, final Set<Long> certifiedAircraftModels) {
        if (systemUsername == null || systemUsername.trim().isEmpty()) {
            throw new IllegalArgumentException("Pilot username is required.");
        }
        if (companyIataCode == null) {
            throw new IllegalArgumentException("Company IATA code is required.");
        }
        if (certifiedAircraftModels == null || certifiedAircraftModels.isEmpty()) {
            throw new IllegalArgumentException("A pilot must have at least one certified aircraft model.");
        }
        this.systemUsername = systemUsername;
        this.companyIataCode = companyIataCode;
        this.certifiedAircraftModels = new HashSet<>(certifiedAircraftModels);
        this.active = Active.valueOf(true);
    }

    public String systemUsername() {
        return this.systemUsername;
    }

    public IataCode companyIataCode() {
        return this.companyIataCode;
    }

    public Set<Long> certifiedAircraftModels() {
        return new HashSet<>(this.certifiedAircraftModels);
    }

    public boolean isActive() {
        return this.active.isActive();
    }

    public void deactivate() {
        this.active = Active.valueOf(false);
    }

    public void activate() {
        this.active = Active.valueOf(true);
    }

    @Override
    public boolean sameAs(final Object other) {
        if (!(other instanceof Pilot)) {
            return false;
        }
        final Pilot that = (Pilot) other;
        if (this == that) {
            return true;
        }
        return this.systemUsername.equals(that.systemUsername);
    }

    @Override
    public Long identity() {
        return this.id;
    }

    @Override
    public boolean equals(final Object o) {
        return DomainEntities.areEqual(this, o);
    }

    @Override
    public int hashCode() {
        return DomainEntities.hashCode(this);
    }

    @Override
    public String toString() {
        return "Pilot: " + systemUsername + " (Company: " + companyIataCode + ", Certified Models: " + certifiedAircraftModels.size() + ")";
    }
}
