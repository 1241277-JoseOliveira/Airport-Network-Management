package eapli.exemplo.pilotmanagement.domain;

import eapli.exemplo.companymanagement.domain.IataCode;
import eapli.framework.domain.model.DomainFactory;

import java.util.HashSet;
import java.util.Set;

/**
 * Builder Pattern (GoF) for the {@link Pilot} Aggregate Root.
 * <p>
 * Provides a fluent interface for constructing Pilot instances, validating
 * the consistency of the object upon {@link #build()}. This ensures that
 * all domain invariants are satisfied before the aggregate is created.
 * </p>
 * <p>
 * Design Decision: The builder delegates final construction to the Pilot
 * constructor, keeping invariant validation centralized (DRY principle).
 * </p>
 *
 * @author US076
 */
public class PilotBuilder implements DomainFactory<Pilot> {

    private String systemUsername;
    private IataCode companyIataCode;
    private Set<Long> certifiedAircraftModels;

    /**
     * Sets the system username for the pilot being built.
     *
     * @param username the unique system username
     * @return this builder instance for method chaining (fluent interface)
     */
    public PilotBuilder withUsername(final String username) {
        this.systemUsername = username;
        return this;
    }

    /**
     * Sets the air transport company IATA code for the pilot.
     * Receives a Value Object, not a primitive — enforcing DDD typing.
     *
     * @param companyIataCode the IataCode Value Object identifying the company
     * @return this builder instance for method chaining
     */
    public PilotBuilder withCompanyIataCode(final IataCode companyIataCode) {
        this.companyIataCode = companyIataCode;
        return this;
    }

    /**
     * Sets the certified aircraft model IDs for the pilot.
     * A defensive copy is taken to prevent external mutation.
     *
     * @param certifiedAircraftModels the set of aircraft model IDs
     * @return this builder instance for method chaining
     */
    public PilotBuilder withCertifiedAircraftModels(final Set<Long> certifiedAircraftModels) {
        this.certifiedAircraftModels = (certifiedAircraftModels != null)
                ? new HashSet<>(certifiedAircraftModels)
                : null;
        return this;
    }

    /**
     * Builds and returns a fully validated {@link Pilot} instance.
     * <p>
     * All domain invariants are enforced by the Pilot constructor,
     * which throws {@link IllegalArgumentException} if any required
     * attribute is missing or invalid.
     * </p>
     *
     * @return a new, valid Pilot aggregate
     * @throws IllegalArgumentException if any domain invariant is violated
     */
    @Override
    public Pilot build() {
        // Delegation to Pilot constructor — single point of invariant validation
        return new Pilot(systemUsername, companyIataCode, certifiedAircraftModels);
    }
}
