package eapli.exemplo.flightplanmanagement.domain;

import eapli.exemplo.flightmanagement.domain.Flight;
import eapli.framework.domain.model.AggregateRoot;
import eapli.framework.domain.model.DomainEntities;
import eapli.framework.validations.Preconditions;
import jakarta.persistence.*;

import java.util.*;

import eapli.exemplo.airportmanagement.domain.IataCode;
import eapli.exemplo.aircraftmanagement.domain.AircraftRegistration;
import eapli.framework.infrastructure.authz.domain.model.Username;

/**
 * Aggregate Root que representa um Plano de Voo.
 *
 * Conforme o glossário do projeto:
 * "A formal description of how a flight takes place, instantiated from a route
 * and including specific operational data like departure date/time, aircraft,
 * pilot, and fuel load."
 *
 * Conforme o documento de justificação de agregados (US11):
 * "FlightPlan is the aggregate root responsible for the structural and temporal
 * coherence of a multi-leg flight. It owns a collection of FlightLeg entities —
 * which are local entities valid only within the FlightPlan aggregate boundary —
 * and enforces that the sequence of legs forms a continuous, chronologically
 * valid journey."
 *
 * Invariantes (validadas no construtor):
 * 1. O FlightPlan deve ter pelo menos um FlightLeg.
 * 2. Para cada par consecutivo de legs, o aeroporto de chegada do leg N deve
 *    ser igual ao aeroporto de partida do leg N+1 (continuidade espacial).
 * 3. O tempo de chegada do leg N deve ser anterior ao tempo de partida do
 *    leg N+1 (continuidade temporal).
 */
@Entity
@Table(name = "FLIGHT_PLAN")
public class FlightPlan implements AggregateRoot<Long> {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @Embedded
    @AttributeOverride(name = "designator", column = @Column(name = "flight_designator", nullable = false))
    private FlightDesignator flightDesignator;

    @jakarta.persistence.Convert(converter = FlightPlanStatusConverter.class)
    @Column(name = "status", nullable = false)
    private FlightPlanStatus status;

    @jakarta.persistence.Convert(converter = FlightTypeConverter.class)
    @Column(name = "flight_type", nullable = false)
    private FlightType type;

    @Embedded
    private RouteDesignator route;

    @Embedded
    @AttributeOverride(name = "registration", column = @Column(name = "aircraft_registration", nullable = true))
    private AircraftRegistration aircraftRegistration;

    @Column(name = "validation_date")
    private java.time.LocalDateTime validationDate;

    @Embedded
    @AttributeOverride(name = "value", column = @Column(name = "pilot_username", nullable = true))
    private Username pilotUsername;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "flight_plan_id")
    @OrderColumn(name = "leg_order")
    private List<FlightLeg> legs = new ArrayList<>();

    protected FlightPlan() {
        // Construtor protegido para ORM (JPA/Hibernate)
    }

    /**
     * Constrói um FlightPlan validando as invariantes do agregado.
     *
     * Conforme a documentação de LPROG: as invariantes são verificadas como
     * parte da "Análise Semântica dependente do Contexto" — neste caso,
     * a validação ocorre no domínio após o Visitor ter preenchido o Builder.
     *
     * @param flightDesignator identificador único do voo
     * @param legs             lista ordenada de flight legs
     */
    public FlightPlan(final FlightDesignator flightDesignator,
                      final FlightType flightType,
                      final RouteDesignator route,
                      final IataCode globalDeparture,
                      final IataCode globalArrival,
                      final AircraftRegistration aircraftRegistration,
                      final Username pilotUsername,
                      final List<FlightLeg> legs) {
        Preconditions.nonNull(flightDesignator, "O designador de voo é obrigatório.");
        Preconditions.nonNull(flightType, "O tipo de voo é obrigatório.");
        Preconditions.nonNull(route, "A rota do voo é obrigatória.");
        Preconditions.nonNull(legs, "A lista de legs é obrigatória.");
        Preconditions.ensure(!legs.isEmpty(), "O plano de voo deve ter pelo menos um leg.");

        // Validação da invariante de coerência global (Origem/Destino globais face aos legs)
        if (globalDeparture != null) {
            Preconditions.ensure(globalDeparture.equals(legs.get(0).departure().airport()),
                    "Coerência de rota inválida: O aeroporto global de partida não coincide com a origem do 1º leg.");
        }
        if (globalArrival != null) {
            Preconditions.ensure(globalArrival.equals(legs.get(legs.size() - 1).arrival().airport()),
                    "Coerência de rota inválida: O aeroporto global de chegada não coincide com o destino do último leg.");
        }

        // Validação de prevenção de ciclos (Aeroporto visitado mais do que uma vez)
        Set<IataCode> visitedAirports = new HashSet<>();
        for (FlightLeg leg : legs) {
            if (!visitedAirports.add(leg.departure().airport())) {
                throw new IllegalArgumentException("Coerência de rota inválida: O aeroporto "
                        + leg.departure().airport() + " é visitado mais de uma vez.");
            }
        }
        IataCode finalAirport = legs.get(legs.size() - 1).arrival().airport();
        if (!visitedAirports.add(finalAirport)) {
            throw new IllegalArgumentException("Coerência de rota inválida: O aeroporto "
                    + finalAirport + " é visitado mais de uma vez.");
        }

        // Validação da invariante de continuidade multi-leg
        // "the arrival airport of leg N must match the departure airport of leg N+1,
        //  and the arrival time of leg N must precede the departure time of leg N+1."
        for (int i = 0; i < legs.size() - 1; i++) {
            FlightLeg current = legs.get(i);
            FlightLeg next = legs.get(i + 1);

            Preconditions.ensure(
                    current.arrival().airport().equals(next.departure().airport()),
                    String.format("Invariante violada: o aeroporto de chegada do Leg %d (%s) "
                                    + "não corresponde ao aeroporto de partida do Leg %d (%s).",
                            current.legNumber(), current.arrival().airport(),
                            next.legNumber(), next.departure().airport()));

            Preconditions.ensure(
                    current.arrival().dateTime().isBefore(next.departure().dateTime()),
                    String.format("Invariante violada: a hora de chegada do Leg %d (%s) "
                                    + "não é anterior à hora de partida do Leg %d (%s).",
                            current.legNumber(), current.arrival().dateTime(),
                            next.legNumber(), next.departure().dateTime()));
        }

        this.flightDesignator = flightDesignator;
        this.type = flightType;
        this.route = route;
        this.aircraftRegistration = aircraftRegistration;
        this.pilotUsername = pilotUsername;
        this.status = FlightPlanStatus.DRAFT;
        this.legs = new ArrayList<>(legs);
    }

    public AircraftRegistration aircraft() { return aircraftRegistration; }
    
    public Username pilot() { return pilotUsername; }

    public RouteDesignator route() {
        return route;
    }

    public FlightType flightType() {
        return type;
    }

    public FlightDesignator flightDesignator() {
        return flightDesignator;
    }

    public FlightPlanStatus status() {
        return status;
    }

    public java.time.LocalDateTime validationDate() {
        return validationDate;
    }

    public List<FlightLeg> legs() {
        return Collections.unmodifiableList(legs);
    }

    /**
     * Applies weather data (wind conditions) to the flight segments.
     *
     * Business rule (US082): if the flight plan was previously tested/validated
     * (i.e., it is in the VALIDATED state, set by US085), the test result is
     * deemed void and the plan reverts to DRAFT.
     *
     * <p>Note: although the {@link FlightPlanStatus} enum declares APPROVED and
     * REJECTED, no transition to those states is implemented in this codebase.
     * The only "tested" state reachable by the existing business logic is
     * VALIDATED, so only that state is checked here.
     *
     * @param weatherUpdates a map from FlightSegment to the new WindCondition
     * @return {@code true} if a previous validation was voided by this operation,
     *         {@code false} otherwise
     */
    public boolean applyWeatherData(Map<FlightSegment, WindCondition> weatherUpdates) {
        Preconditions.nonNull(weatherUpdates, "Weather updates map must not be null.");

        boolean previousValidationVoided = false;

        if (!weatherUpdates.isEmpty()) {
            // Void the previous test if the plan is in the VALIDATED state (US085 output).
            if (this.status == FlightPlanStatus.VALIDATED) {
                this.status = FlightPlanStatus.DRAFT;
                previousValidationVoided = true;
            }

            for (Map.Entry<FlightSegment, WindCondition> entry : weatherUpdates.entrySet()) {
                entry.getKey().updateWindCondition(entry.getValue());
            }
        }

        return previousValidationVoided;
    }

    public void markAsValidated() {
        if (this.status != FlightPlanStatus.DRAFT) {
            throw new IllegalStateException(
                "Only DRAFT flight plans can be validated. Current status: " + this.status);
        }
        this.status = FlightPlanStatus.VALIDATED;
        this.validationDate = java.time.LocalDateTime.now();
    }

    @Override
    public boolean sameAs(Object other) {
        return DomainEntities.areEqual(this, other);
    }

    @Override
    public Long identity() {
        return this.id;
    }

    @Override
    public String toString() {
        return "FlightPlan{" + flightDesignator + ", status=" + status
                + ", legs=" + legs.size() + "}";
    }
}
