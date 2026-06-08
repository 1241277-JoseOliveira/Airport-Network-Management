package eapli.exemplo.flightplanmanagement.domain;

import eapli.exemplo.airportmanagement.domain.Coordinates;
import eapli.framework.validations.Preconditions;
import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Entidade local do agregado FlightPlan que representa um segmento de rota.
 *
 * Conforme o glossário do projeto:
 * "A linear path connecting two points in space, characterized by starting and
 * ending node coordinates, allowed altitude slots, width, and wind data."
 *
 * Um FlightSegment contém:
 * - Coordenada inicial (startCoordinates) e final (endCoordinates)
 * - Lista de AltitudeSlot (altitudes permitidas neste segmento)
 * - WindCondition (condição de vento no segmento)
 *
 * Esta entidade só existe dentro do contexto de um FlightLeg, que por sua vez
 * só existe dentro de um FlightPlan (Aggregate Root).
 */
@Entity
@Table(name = "FLIGHT_SEGMENT")
public class FlightSegment {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "latitude", column = @Column(name = "start_latitude")),
            @AttributeOverride(name = "longitude", column = @Column(name = "start_longitude"))
    })
    private Coordinates startCoordinates;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "latitude", column = @Column(name = "end_latitude")),
            @AttributeOverride(name = "longitude", column = @Column(name = "end_longitude"))
    })
    private Coordinates endCoordinates;

    @ElementCollection
    @CollectionTable(name = "SEGMENT_ALTITUDE_SLOTS", joinColumns = @JoinColumn(name = "segment_id"))
    private List<AltitudeSlot> altitudeSlots = new ArrayList<>();

    @Embedded
    private WindCondition windCondition;

    protected FlightSegment() {
        // Construtor protegido para ORM (JPA/Hibernate)
    }

    public FlightSegment(final Coordinates startCoordinates,
                         final Coordinates endCoordinates,
                         final List<AltitudeSlot> altitudeSlots,
                         final WindCondition windCondition) {
        Preconditions.nonNull(startCoordinates, "As coordenadas iniciais do segmento são obrigatórias.");
        Preconditions.nonNull(endCoordinates, "As coordenadas finais do segmento são obrigatórias.");
        Preconditions.ensure(!startCoordinates.equals(endCoordinates), "As coordenadas de início e fim do segmento têm de ser diferentes.");
        Preconditions.nonNull(altitudeSlots, "A lista de altitude slots é obrigatória.");
        Preconditions.ensure(!altitudeSlots.isEmpty(), "O segmento deve ter pelo menos um altitude slot.");
        Preconditions.nonNull(windCondition, "A condição de vento do segmento é obrigatória.");
        this.startCoordinates = startCoordinates;
        this.endCoordinates = endCoordinates;
        this.altitudeSlots = new ArrayList<>(altitudeSlots);
        this.windCondition = windCondition;
    }

    public Coordinates startCoordinates() {
        return startCoordinates;
    }

    public Coordinates endCoordinates() {
        return endCoordinates;
    }

    public List<AltitudeSlot> altitudeSlots() {
        return Collections.unmodifiableList(altitudeSlots);
    }

    public WindCondition windCondition() {
        return windCondition;
    }

    public FlightSegment updateWindCondition(WindCondition newWindCondition)
    {
        Preconditions.nonNull(newWindCondition);
        this.windCondition = newWindCondition;
        return this;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        FlightSegment other = (FlightSegment) o;
        return Objects.equals(id, other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return startCoordinates + " -> " + endCoordinates;
    }
}
