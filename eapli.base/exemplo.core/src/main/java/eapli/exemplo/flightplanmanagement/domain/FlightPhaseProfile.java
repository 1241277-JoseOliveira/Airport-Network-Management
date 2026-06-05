package eapli.exemplo.flightplanmanagement.domain;

import eapli.framework.domain.model.ValueObject;
import eapli.framework.validations.Preconditions;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.util.Objects;
import java.util.Set;

/**
 * Value Object que representa o perfil de uma fase de voo (Climb, Cruise ou Descend).
 * Contém a identificação da fase, a velocidade e a altitude associadas.
 *
 * Nota: {@code altitude} é opcional para a fase Cruise — o simulador C não requer
 * a altitude de cruzeiro no cabeçalho da fase (usa a do Climb como referência).
 */
@Embeddable
public class FlightPhaseProfile implements ValueObject {

    private static final Set<String> VALID_PHASES = Set.of("Climb", "Cruise", "Descend");

    @Column(name = "phase_type", nullable = false)
    private String phaseType;

    // Campos embedded inline — desambiguados via @AttributeOverrides em FlightProfile
    private double speedKnots;

    // nullable=true: altitude pode ser nula na fase Cruise
    @Column(name = "altitude_metres", nullable = true)
    private Double altitudeMetres;

    protected FlightPhaseProfile() {
        // Construtor protegido para ORM (JPA/Hibernate)
    }

    /**
     * Constrói um FlightPhaseProfile.
     *
     * @param phaseType       tipo da fase — "Climb", "Cruise" ou "Descend" (case-insensitive)
     * @param speed           velocidade em knots (obrigatório)
     * @param altitude        altitude em metros (pode ser null para Cruise)
     */
    public FlightPhaseProfile(final String phaseType, final PhaseSpeed speed, final PhaseAltitude altitude) {
        Preconditions.nonNull(phaseType, "O tipo de fase de voo é obrigatório.");
        Preconditions.nonNull(speed, "A velocidade da fase é obrigatória.");
        Preconditions.ensure(!phaseType.trim().isEmpty(), "O tipo de fase não pode ser vazio.");

        // Normaliza: primeira letra maiúscula
        String normalized = phaseType.substring(0, 1).toUpperCase() + phaseType.substring(1).toLowerCase();
        Preconditions.ensure(VALID_PHASES.contains(normalized),
                "Tipo de fase inválido: '" + phaseType + "'. Tipos válidos: Climb, Cruise, Descend.");

        this.phaseType = normalized;
        this.speedKnots = speed.speedKnots();
        this.altitudeMetres = (altitude != null) ? altitude.altitudeMetres() : null;
    }

    public String phaseType() {
        return phaseType;
    }

    public PhaseSpeed speed() {
        return new PhaseSpeed(speedKnots);
    }

    /**
     * @return a altitude da fase, ou null se não definida (e.g. Cruise sem altitude)
     */
    public PhaseAltitude altitude() {
        return (altitudeMetres != null) ? new PhaseAltitude(altitudeMetres) : null;
    }

    public double speedKnotsValue() {
        return speedKnots;
    }

    public double altitudeMetresValue() {
        return (altitudeMetres != null) ? altitudeMetres : 0.0;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        FlightPhaseProfile other = (FlightPhaseProfile) o;
        return Objects.equals(phaseType, other.phaseType)
                && Double.compare(speedKnots, other.speedKnots) == 0
                && Objects.equals(altitudeMetres, other.altitudeMetres);
    }

    @Override
    public int hashCode() {
        return Objects.hash(phaseType, speedKnots, altitudeMetres);
    }

    @Override
    public String toString() {
        return String.format("%s[speed=%.1f kt, alt=%s m]",
                phaseType, speedKnots, altitudeMetres != null ? String.format("%.1f", altitudeMetres) : "N/A");
    }
}
