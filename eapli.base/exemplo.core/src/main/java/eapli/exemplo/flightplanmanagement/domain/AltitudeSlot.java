package eapli.exemplo.flightplanmanagement.domain;

import eapli.framework.domain.model.ValueObject;
import eapli.framework.validations.Preconditions;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.util.Objects;

/**
 * Value Object que representa um slot de altitude permitido num FlightSegment.
 * O valor é expresso em pés (feet) e deve ser positivo.
 * Um segmento pode ter vários AltitudeSlots representando as altitudes autorizadas.
 */
@Embeddable
public class AltitudeSlot implements ValueObject {

    @Column(name = "altitude_feet")
    private int levelFeet;

    protected AltitudeSlot() {
        // Construtor protegido para ORM (JPA/Hibernate)
    }

    public AltitudeSlot(final int levelFeet) {
        Preconditions.ensure(levelFeet > 0, "A altitude deve ser superior a 0 pés.");
        this.levelFeet = levelFeet;
    }

    public int levelFeet() {
        return levelFeet;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        AltitudeSlot other = (AltitudeSlot) o;
        return levelFeet == other.levelFeet;
    }

    @Override
    public int hashCode() {
        return Objects.hash(levelFeet);
    }

    @Override
    public String toString() {
        return levelFeet + " ft";
    }
}
