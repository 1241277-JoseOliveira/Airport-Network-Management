package eapli.exemplo.flightplanmanagement.domain;

import eapli.exemplo.airportmanagement.domain.Coordinates;
import eapli.exemplo.airportmanagement.domain.IataCode;
import eapli.exemplo.aircraftmanagement.domain.AircraftRegistration;
import eapli.framework.infrastructure.authz.domain.model.Username;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Builder para construção incremental de um FlightPlan durante a travessia
 * da Parse Tree pelo Visitor (padrão de Análise Semântica em LPROG).
 *
 * Em vez de exigir todos os dados no momento da construção, o Builder permite
 * que o Visitor vá preenchendo os campos à medida que percorre os nós da árvore
 * (visitFlightHeader → visitDepartureDecl → visitLeg → visitSegment → ...).
 * No final, o método build() invoca o construtor do FlightPlan, que valida
 * todas as invariantes do agregado.
 *
 * Este padrão corresponde à implementação de "atributos sintetizados" em LPROG:
 * os valores são calculados durante a descida recursiva e acumulados no Builder.
 */
public class FlightPlanBuilder {

    private FlightDesignator flightDesignator;
    private FlightType flightType = FlightType.UNKNOWN;
    private RouteDesignator routeDesignator;
    
    private IataCode globalDepartureAirport;
    private IataCode globalArrivalAirport;
    
    private AircraftRegistration aircraftRegistration;
    private Username pilotUsername;

    // Estado temporário para construção dos legs
    private final List<FlightLeg> legs = new ArrayList<>();

    // --- Estado temporário do leg em construção ---
    private int currentLegNumber;
    private IataCode currentLegDepartureAirport;
    private IataCode currentLegArrivalAirport;
    private LocalDateTime currentLegDepartureTime;
    private LocalDateTime currentLegArrivalTime;
    private FuelLoad currentLegFuelLoad;
    private final List<FlightSegment> currentLegSegments = new ArrayList<>();
    /** Perfil de voo opcional para o leg em construcção (pode ser null). */
    private FlightProfile currentLegFlightProfile;

    // --- Estado temporário do segmento em construção ---
    private Coordinates currentSegmentStart;
    private Coordinates currentSegmentEnd;
    private final List<AltitudeSlot> currentSegmentAltitudes = new ArrayList<>();
    private WindCondition currentSegmentWind;

    // --- Setters para o Visitor ---

    public FlightPlanBuilder withFlightDesignator(final FlightDesignator designator) {
        this.flightDesignator = designator;
        return this;
    }

    /**
     * Retorna o designador de voo acumulado pelo Visitor.
     * Usado pelo controller para verificar unicidade antes do build().
     */
    public FlightDesignator getFlightDesignator() {
        return this.flightDesignator;
    }

    public FlightPlanBuilder withFlightType(final FlightType type) {
        this.flightType = type;
        return this;
    }

    public FlightPlanBuilder withRoute(final RouteDesignator route) {
        this.routeDesignator = route;
        return this;
    }

    public FlightPlanBuilder withGlobalDeparture(final IataCode airport) {
        this.globalDepartureAirport = airport;
        return this;
    }

    public FlightPlanBuilder withGlobalArrival(final IataCode airport) {
        this.globalArrivalAirport = airport;
        return this;
    }

    public FlightPlanBuilder withAircraft(final AircraftRegistration reg) {
        this.aircraftRegistration = reg;
        return this;
    }

    public FlightPlanBuilder withPilot(final Username pilot) {
        this.pilotUsername = pilot;
        return this;
    }

    // --- Gestão de Legs ---

    /**
     * Inicia a construção de um novo FlightLeg.
     * Limpa o estado temporário do leg anterior.
     */
    public FlightPlanBuilder startLeg(final int legNumber) {
        this.currentLegNumber = legNumber;
        this.currentLegDepartureAirport = null;
        this.currentLegArrivalAirport = null;
        this.currentLegDepartureTime = null;
        this.currentLegArrivalTime = null;
        this.currentLegFuelLoad = null;
        this.currentLegSegments.clear();
        this.currentLegFlightProfile = null;
        return this;
    }

    public FlightPlanBuilder withLegDeparture(final IataCode airport, final LocalDateTime time) {
        this.currentLegDepartureAirport = airport;
        this.currentLegDepartureTime = time;
        return this;
    }

    public FlightPlanBuilder withLegArrival(final IataCode airport, final LocalDateTime time) {
        this.currentLegArrivalAirport = airport;
        this.currentLegArrivalTime = time;
        return this;
    }

    public FlightPlanBuilder withLegFuel(final FuelLoad fuelLoad) {
        this.currentLegFuelLoad = fuelLoad;
        return this;
    }

    /**
     * Define o perfil de voo (FLIGHT_PROFILE) para o leg em construcção.
     * Chamado pelo Visitor após processar o bloco FLIGHT_PROFILE do DSL.
     *
     * @param profile o perfil; pode ser null se o DSL não incluir FLIGHT_PROFILE
     */
    public FlightPlanBuilder withCurrentLegProfile(final FlightProfile profile) {
        this.currentLegFlightProfile = profile;
        return this;
    }

    /**
     * Finaliza a construção do leg em curso e adiciona-o à lista de legs.
     * Constrói os Value Objects DepartureInfo e ArrivalInfo a partir dos dados acumulados.
     */
    public FlightPlanBuilder endLeg() {
        DepartureInfo depInfo = new DepartureInfo(currentLegDepartureAirport, currentLegDepartureTime);
        ArrivalInfo arrInfo = new ArrivalInfo(currentLegArrivalAirport, currentLegArrivalTime);
        FlightLeg leg = new FlightLeg(currentLegNumber, depInfo, arrInfo,
                currentLegFuelLoad, new ArrayList<>(currentLegSegments));
        if (currentLegFlightProfile != null) {
            leg.withFlightProfile(currentLegFlightProfile);
        }
        legs.add(leg);
        return this;
    }

    // --- Gestão de Segmentos ---

    /**
     * Inicia a construção de um novo FlightSegment dentro do leg em curso.
     * Limpa o estado temporário do segmento anterior.
     */
    public FlightPlanBuilder startSegment() {
        this.currentSegmentStart = null;
        this.currentSegmentEnd = null;
        this.currentSegmentAltitudes.clear();
        this.currentSegmentWind = null;
        return this;
    }

    public FlightPlanBuilder withSegmentStart(final Coordinates start) {
        this.currentSegmentStart = start;
        return this;
    }

    public FlightPlanBuilder withSegmentEnd(final Coordinates end) {
        this.currentSegmentEnd = end;
        return this;
    }

    public FlightPlanBuilder addAltitudeSlot(final AltitudeSlot slot) {
        this.currentSegmentAltitudes.add(slot);
        return this;
    }

    public FlightPlanBuilder withSegmentWind(final WindCondition wind) {
        this.currentSegmentWind = wind;
        return this;
    }

    /**
     * Finaliza a construção do segmento em curso e adiciona-o à lista de segmentos do leg.
     */
    public FlightPlanBuilder endSegment() {
        FlightSegment segment = new FlightSegment(
                currentSegmentStart, currentSegmentEnd,
                new ArrayList<>(currentSegmentAltitudes), currentSegmentWind);
        currentLegSegments.add(segment);
        return this;
    }

    // --- Build Final ---

    /**
     * Constrói o FlightPlan final.
     * Aqui são validadas todas as invariantes do agregado (continuidade espacial
     * e temporal dos legs), conforme definido no construtor do FlightPlan.
     *
     * @return instância validada de FlightPlan
     * @throws IllegalArgumentException se alguma invariante for violada
     */
    public FlightPlan build() {
        return new FlightPlan(flightDesignator, flightType, routeDesignator, globalDepartureAirport, globalArrivalAirport, aircraftRegistration, pilotUsername, legs);
    }
}
