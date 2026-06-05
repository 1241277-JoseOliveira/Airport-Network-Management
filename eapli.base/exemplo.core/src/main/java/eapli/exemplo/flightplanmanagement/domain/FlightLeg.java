package eapli.exemplo.flightplanmanagement.domain;

import eapli.framework.validations.Preconditions;
import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Entidade local do agregado FlightPlan que representa um trecho (leg) de voo.
 *
 * Conforme o glossário do projeto:
 * "A single, non-stop journey segment between two airports within a flight plan,
 * defined by one take-off and one landing, containing operational data like
 * departure, arrival, and fuel."
 *
 * Um FlightLeg é composto por:
 * - legNumber: número sequencial do trecho
 * - departure: DepartureInfo (aeroporto + data/hora de partida)
 * - arrival: ArrivalInfo (aeroporto + data/hora de chegada)
 * - fuelLoad: FuelLoad (carga de combustível em kg)
 * - segments: Lista de FlightSegment (segmentos da rota aérea)
 *
 * Esta entidade só existe dentro do contexto de um FlightPlan (Aggregate Root).
 */
@Entity
@Table(name = "FLIGHT_LEG")
public class FlightLeg {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @Column(name = "leg_number", nullable = false)
    private int legNumber;

    @Embedded
    private DepartureInfo departure;

    @Embedded
    private ArrivalInfo arrival;

    @Embedded
    private FuelLoad fuelLoad;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "leg_id")
    @OrderColumn(name = "segment_order")
    private List<FlightSegment> segments = new ArrayList<>();

    /**
     * Perfil de voo opcional (FLIGHT_PROFILE do DSL).
     * Pode ser null quando o DSL não inclui o bloco FLIGHT_PROFILE.
     */
    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "climbProfile.phaseType",      column = @Column(name = "climb_phase_type")),
            @AttributeOverride(name = "climbProfile.speedKnots",     column = @Column(name = "climb_speed_knots")),
            @AttributeOverride(name = "climbProfile.altitudeMetres", column = @Column(name = "climb_altitude_metres")),
            @AttributeOverride(name = "cruiseProfile.phaseType",     column = @Column(name = "cruise_phase_type")),
            @AttributeOverride(name = "cruiseProfile.speedKnots",    column = @Column(name = "cruise_speed_knots")),
            @AttributeOverride(name = "cruiseProfile.altitudeMetres",column = @Column(name = "cruise_altitude_metres", nullable = true)),
            @AttributeOverride(name = "descendProfile.phaseType",    column = @Column(name = "descend_phase_type")),
            @AttributeOverride(name = "descendProfile.speedKnots",   column = @Column(name = "descend_speed_knots")),
            @AttributeOverride(name = "descendProfile.altitudeMetres",column = @Column(name = "descend_altitude_metres"))
    })
    private FlightProfile flightProfile;

    protected FlightLeg() {
        // Construtor protegido para ORM (JPA/Hibernate)
    }

    public FlightLeg(final int legNumber,
                     final DepartureInfo departure,
                     final ArrivalInfo arrival,
                     final FuelLoad fuelLoad,
                     final List<FlightSegment> segments) {
        Preconditions.ensure(legNumber > 0, "O número do leg deve ser superior a 0.");
        Preconditions.nonNull(departure, "A informação de partida do leg é obrigatória.");
        Preconditions.nonNull(arrival, "A informação de chegada do leg é obrigatória.");
        Preconditions.nonNull(fuelLoad, "A carga de combustível do leg é obrigatória.");
        Preconditions.nonNull(segments, "A lista de segmentos é obrigatória.");
        Preconditions.ensure(!segments.isEmpty(), "O leg deve ter pelo menos um segmento de rota.");
        // Validação semântica: a hora de chegada deve ser posterior à de partida
        Preconditions.ensure(arrival.dateTime().isAfter(departure.dateTime()),
                "A hora de chegada do leg deve ser posterior à hora de partida.");
        this.legNumber = legNumber;
        this.departure = departure;
        this.arrival = arrival;
        this.fuelLoad = fuelLoad;
        this.segments = new ArrayList<>(segments);
    }

    public int legNumber() {
        return legNumber;
    }

    public DepartureInfo departure() {
        return departure;
    }

    public ArrivalInfo arrival() {
        return arrival;
    }

    public FuelLoad fuelLoad() {
        return fuelLoad;
    }

    public List<FlightSegment> segments() {
        return Collections.unmodifiableList(segments);
    }

    /**
     * Define o perfil de voo deste leg (pós-construção, opcional).
     * Permite encadeamento: leg.withFlightProfile(profile).
     *
     * @param profile o perfil de voo; pode ser null para remover o perfil
     * @return this, para encadeamento
     */
    public FlightLeg withFlightProfile(final FlightProfile profile) {
        this.flightProfile = profile;
        return this;
    }

    /**
     * @return o perfil de voo, ou null se não definido
     */
    public FlightProfile flightProfile() {
        return flightProfile;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        FlightLeg other = (FlightLeg) o;
        return Objects.equals(id, other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Leg " + legNumber + ": " + departure + " -> " + arrival;
    }
}
