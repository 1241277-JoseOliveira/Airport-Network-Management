package eapli.exemplo.flightplanmanagement.domain;

import eapli.framework.domain.model.ValueObject;
import eapli.framework.validations.Preconditions;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.AttributeOverrides;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.Embedded;
import java.util.Objects;

/**
 * Value Object que agrega os perfis das três fases operacionais de um voo:
 * subida (Climb), cruzeiro (Cruise) e descida (Descend).
 *
 * Mapeamento JPA: como {@code FlightPhaseProfile} é embeddable com campos
 * {@code phaseType}, {@code speedKnots} e {@code altitude_metres}, os
 * {@code @AttributeOverrides} desambiguam as três instâncias na mesma tabela FLIGHT_LEG.
 */
@Embeddable
public class FlightProfile implements ValueObject {

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "phaseType",      column = @Column(name = "climb_phase_type")),
            @AttributeOverride(name = "speedKnots",     column = @Column(name = "climb_speed_knots")),
            @AttributeOverride(name = "altitudeMetres", column = @Column(name = "climb_altitude_metres"))
    })
    private FlightPhaseProfile climbProfile;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "phaseType",      column = @Column(name = "cruise_phase_type")),
            @AttributeOverride(name = "speedKnots",     column = @Column(name = "cruise_speed_knots")),
            @AttributeOverride(name = "altitudeMetres", column = @Column(name = "cruise_altitude_metres", nullable = true))
    })
    private FlightPhaseProfile cruiseProfile;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "phaseType",      column = @Column(name = "descend_phase_type")),
            @AttributeOverride(name = "speedKnots",     column = @Column(name = "descend_speed_knots")),
            @AttributeOverride(name = "altitudeMetres", column = @Column(name = "descend_altitude_metres"))
    })
    private FlightPhaseProfile descendProfile;

    protected FlightProfile() {
        // Construtor protegido para ORM (JPA/Hibernate)
    }

    public FlightProfile(final FlightPhaseProfile climbProfile,
                         final FlightPhaseProfile cruiseProfile,
                         final FlightPhaseProfile descendProfile) {
        Preconditions.nonNull(climbProfile,   "O perfil de subida (Climb) é obrigatório.");
        Preconditions.nonNull(cruiseProfile,  "O perfil de cruzeiro (Cruise) é obrigatório.");
        Preconditions.nonNull(descendProfile, "O perfil de descida (Descend) é obrigatório.");
        this.climbProfile   = climbProfile;
        this.cruiseProfile  = cruiseProfile;
        this.descendProfile = descendProfile;
    }

    public FlightPhaseProfile climbProfile() {
        return climbProfile;
    }

    public FlightPhaseProfile cruiseProfile() {
        return cruiseProfile;
    }

    public FlightPhaseProfile descendProfile() {
        return descendProfile;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        FlightProfile other = (FlightProfile) o;
        return Objects.equals(climbProfile,   other.climbProfile)
                && Objects.equals(cruiseProfile,  other.cruiseProfile)
                && Objects.equals(descendProfile, other.descendProfile);
    }

    @Override
    public int hashCode() {
        return Objects.hash(climbProfile, cruiseProfile, descendProfile);
    }

    @Override
    public String toString() {
        return "FlightProfile{" + climbProfile + " | " + cruiseProfile + " | " + descendProfile + "}";
    }
}
