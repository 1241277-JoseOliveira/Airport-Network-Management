package eapli.exemplo.companymanagement.domain;

import eapli.framework.domain.model.ValueObject;
import eapli.framework.validations.Preconditions;
import jakarta.persistence.Embeddable;
import java.util.Objects;

/**
 * Value Object representing an ICAO airline designator code.
 * <p>
 * An ICAO airline designator is a three-character alphanumeric code assigned by
 * the International Civil Aviation Organization (ICAO) to identify an airline.
 * Examples: "TAP" (TAP Air Portugal), "BAW" (British Airways), "DLH" (Lufthansa).
 * </p>
 *
 * @author DDD Domain Layer – US060
 */
@Embeddable
public class IcaoCode implements ValueObject, Comparable<IcaoCode> {

    private static final long serialVersionUID = 1L;

    private static final String ICAO_REGEX = "[A-Za-z0-9]{3}";

    private String code;

    protected IcaoCode() {
        // for ORM only
    }

    /**
     * Creates a new ICAO airline code.
     *
     * @param code the 3-character alphanumeric ICAO airline designator
     * @throws IllegalArgumentException if the code is null or does not match the expected format
     */
    public IcaoCode(final String code) {
        Preconditions.nonNull(code, "ICAO code must not be null.");
        Preconditions.ensure(code.matches(ICAO_REGEX),
                "ICAO code must be exactly 3 alphanumeric characters, but was: \"" + code + "\"");
        this.code = code.toUpperCase();
    }

    /**
     * Factory method for creating an IcaoCode from a string.
     *
     * @param code the ICAO airline designator
     * @return a new IcaoCode instance
     */
    public static IcaoCode valueOf(final String code) {
        return new IcaoCode(code);
    }

    @Override
    public int compareTo(final IcaoCode other) {
        return this.code.compareTo(other.code);
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        final IcaoCode that = (IcaoCode) o;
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
