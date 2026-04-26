package eapli.exemplo.companymanagement.domain;

import eapli.framework.domain.model.AggregateRoot;
import eapli.framework.domain.model.DomainEntities;
import eapli.framework.validations.Preconditions;
import jakarta.persistence.*;

/**
 * Aggregate Root representing an Air Transport Company (airline).
 * <p>
 * Each airline is uniquely identified by its {@link IataCode} (2-char designator)
 * and also carries a unique {@link IcaoCode} (3-char designator) plus a human-readable
 * designation (company name).
 * </p>
 * <p>
 * This entity is the root of the {@code companymanagement} aggregate, created as
 * part of US060 – "Register an air transport company".
 * </p>
 *
 * @author DDD Domain Layer – US060
 */
@Entity
@Table(name = "AIR_TRANSPORT_COMPANY", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"icao_code"})
})
public class AirTransportCompany implements AggregateRoot<IataCode> {

    private static final long serialVersionUID = 1L;

    @Version
    private Long version;

    @EmbeddedId
    @AttributeOverride(name = "code", column = @Column(name = "iata_code"))
    private IataCode iataCode;

    @Embedded
    @AttributeOverride(name = "code", column = @Column(name = "icao_code", unique = true, nullable = false))
    private IcaoCode icaoCode;

    @Column(name = "designation", nullable = false)
    private String designation;

    protected AirTransportCompany() {
        // for ORM only
    }

    /**
     * Creates a new Air Transport Company.
     *
     * @param iataCode    the IATA airline designator (identity)
     * @param icaoCode    the ICAO airline designator (unique)
     * @param designation the company name / designation
     */
    public AirTransportCompany(final IataCode iataCode, final IcaoCode icaoCode,
                                final String designation) {
        Preconditions.nonNull(iataCode, "IATA code is required.");
        Preconditions.nonNull(icaoCode, "ICAO code is required.");
        Preconditions.nonEmpty(designation, "Designation (company name) is required.");

        this.iataCode = iataCode;
        this.icaoCode = icaoCode;
        this.designation = designation;
    }

    /**
     * Returns the ICAO airline designator.
     *
     * @return the ICAO code
     */
    public IcaoCode icaoCode() {
        return this.icaoCode;
    }

    /**
     * Returns the company designation (name).
     *
     * @return the company name
     */
    public String designation() {
        return this.designation;
    }

    @Override
    public boolean sameAs(final Object other) {
        if (!(other instanceof AirTransportCompany)) {
            return false;
        }
        final AirTransportCompany that = (AirTransportCompany) other;
        if (this == that) {
            return true;
        }

        return this.iataCode.equals(that.iataCode)
                && this.icaoCode.equals(that.icaoCode)
                && this.designation.equals(that.designation);
    }

    @Override
    public IataCode identity() {
        return this.iataCode;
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
        return iataCode + " / " + icaoCode + " – " + designation;
    }
}
