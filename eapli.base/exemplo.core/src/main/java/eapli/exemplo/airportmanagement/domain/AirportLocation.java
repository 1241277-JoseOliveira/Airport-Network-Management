package eapli.exemplo.airportmanagement.domain;

import eapli.framework.domain.model.ValueObject;
import eapli.framework.validations.Preconditions;
import jakarta.persistence.Embeddable;
import jakarta.persistence.Embedded;
import java.util.Objects;

@Embeddable
public class AirportLocation implements ValueObject {
    private String airportName;
    private String town;

    @Embedded
    private CountryCode countryCode;

    protected AirportLocation() {
        // for ORM only
    }

    public AirportLocation(final String name, final String town, final CountryCode country) {
        Preconditions.nonEmpty(name, "O nome do aeroporto é obrigatório.");
        Preconditions.nonEmpty(town, "A cidade é obrigatória.");
        Preconditions.nonNull(country, "O país é obrigatório.");
        this.airportName = name;
        this.town = town;
        this.countryCode = country;
    }

    public String airportName() {
        return airportName;
    }

    public String town() {
        return town;
    }

    public CountryCode countryCode() {
        return countryCode;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        AirportLocation other = (AirportLocation) o;
        return Objects.equals(airportName, other.airportName)
                && Objects.equals(town, other.town)
                && Objects.equals(countryCode, other.countryCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(airportName, town, countryCode);
    }

    @Override
    public String toString() {
        return airportName + ", " + town + " (" + countryCode + ")";
    }
}