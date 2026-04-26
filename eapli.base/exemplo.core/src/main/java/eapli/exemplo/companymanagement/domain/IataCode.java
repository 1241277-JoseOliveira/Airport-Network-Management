package eapli.exemplo.companymanagement.domain;

import eapli.framework.domain.model.ValueObject;
import eapli.framework.validations.Preconditions;
import jakarta.persistence.Embeddable;
import java.util.Objects;

/**
 * Value Object representing an IATA airline designator code.
 * <p>
 * An IATA airline designator is a two-character alphanumeric code assigned by
 * the International Air Transport Association (IATA) to identify an airline.
 * Examples: "TP" (TAP Air Portugal), "BA" (British Airways), "LH" (Lufthansa).
 * </p>
 *
 * @author DDD Domain Layer – US060
 */
@Embeddable
public class IataCode implements ValueObject, Comparable<IataCode> {

    private static final long serialVersionUID = 1L;

    private static final String IATA_REGEX = "[A-Za-z0-9]{2}";

    private String code;

    protected IataCode() {
        // for ORM only
    }

    /**
     * Creates a new IATA airline code.
     *
     * @param code the 2-character alphanumeric IATA airline designator
     * @throws IllegalArgumentException if the code is null or does not match the expected format
     */
    public IataCode(final String code) {
        Preconditions.nonNull(code, "IATA code must not be null.");
        Preconditions.ensure(code.matches(IATA_REGEX),
                "IATA code must be exactly 2 alphanumeric characters, but was: \"" + code + "\"");
        this.code = code.toUpperCase();
    }

    /**
     * Factory method for creating an IataCode from a string.
     *
     * @param code the IATA airline designator
     * @return a new IataCode instance
     */
    public static IataCode valueOf(final String code) {
        return new IataCode(code);
    }

    @Override
    public int compareTo(final IataCode other) {
        return this.code.compareTo(other.code);
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        final IataCode that = (IataCode) o;
        return Objects.equals(code, that.code);
    }

    @Override
    public int hashCode() {
        return Objects.hash(code);
    }

    @Override
    public String toString() {
        return this.code;
    }
}
