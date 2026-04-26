package eapli.exemplo.companymanagement.domain;

import eapli.framework.domain.model.DomainFactory;

/**
 * Builder for {@link AirTransportCompany} following the DDD Factory pattern.
 * <p>
 * Allows step-by-step construction and validation of an AirTransportCompany aggregate.
 * Implements {@link DomainFactory} from the eapli.framework.
 * </p>
 *
 * <pre>
 * AirTransportCompany company = new AirTransportCompanyBuilder()
 *         .withIataCode("TP")
 *         .withIcaoCode("TAP")
 *         .withDesignation("TAP Air Portugal")
 *         .build();
 * </pre>
 *
 * @author DDD Domain Layer – US060
 */
public class AirTransportCompanyBuilder implements DomainFactory<AirTransportCompany> {

    private IataCode iataCode;
    private IcaoCode icaoCode;
    private String designation;

    /**
     * Sets the IATA airline designator from a raw string.
     *
     * @param iataCode the 2-character alphanumeric IATA code
     * @return this builder instance
     */
    public AirTransportCompanyBuilder withIataCode(final String iataCode) {
        this.iataCode = new IataCode(iataCode);
        return this;
    }

    /**
     * Sets the IATA airline designator from an existing Value Object.
     *
     * @param iataCode the IATA code value object
     * @return this builder instance
     */
    public AirTransportCompanyBuilder withIataCode(final IataCode iataCode) {
        this.iataCode = iataCode;
        return this;
    }

    /**
     * Sets the ICAO airline designator from a raw string.
     *
     * @param icaoCode the 3-character alphanumeric ICAO code
     * @return this builder instance
     */
    public AirTransportCompanyBuilder withIcaoCode(final String icaoCode) {
        this.icaoCode = new IcaoCode(icaoCode);
        return this;
    }

    /**
     * Sets the ICAO airline designator from an existing Value Object.
     *
     * @param icaoCode the ICAO code value object
     * @return this builder instance
     */
    public AirTransportCompanyBuilder withIcaoCode(final IcaoCode icaoCode) {
        this.icaoCode = icaoCode;
        return this;
    }

    /**
     * Sets the company designation (name).
     *
     * @param designation the human-readable airline name
     * @return this builder instance
     */
    public AirTransportCompanyBuilder withDesignation(final String designation) {
        this.designation = designation;
        return this;
    }

    @Override
    public AirTransportCompany build() {
        return new AirTransportCompany(iataCode, icaoCode, designation);
    }
}
