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

    @Column(name = "width_feet")
    private int widthFeet;

    protected AltitudeSlot() {
        // Construtor protegido para ORM (JPA/Hibernate)
    }

    public AltitudeSlot(final int levelFeet, final int widthFeet) {
        Preconditions.ensure(levelFeet > 0, "A altitude deve ser superior a 0 pés.");
        Preconditions.ensure(widthFeet > 0, "A largura (width) deve ser estritamente superior a 0.");
        this.levelFeet = levelFeet;
        this.widthFeet = widthFeet;
    }

    public int levelFeet() {
        return levelFeet;
    }

    public int widthFeet() {
        return widthFeet;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        AltitudeSlot other = (AltitudeSlot) o;
        return levelFeet == other.levelFeet && widthFeet == other.widthFeet;
    }

    @Override
    public int hashCode() {
        return Objects.hash(levelFeet, widthFeet);
    }

    @Override
    public String toString() {
        return levelFeet + " ft (Width: " + widthFeet + ")";
    }
}
