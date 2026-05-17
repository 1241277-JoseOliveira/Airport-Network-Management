package eapli.exemplo.aircontrolarea.domain;

import eapli.exemplo.airportmanagement.domain.Coordinates;
import eapli.framework.domain.model.AggregateRoot;
import eapli.framework.domain.model.DomainEntities;
import eapli.framework.validations.Preconditions;
import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Aggregate Root que representa uma Área de Controlo Aéreo.
 *
 * Cada AirControlArea é identificada por um {@link AreaCode} único e possui
 * um polígono de fronteira geográfica definido por uma lista de {@link Coordinates}
 * (mínimo 3 vértices) e uma reserva mínima de combustível ({@link FuelCapacity}).
 */
@Entity
@Table(name = "AIR_CONTROL_AREA")
public class AirControlArea implements AggregateRoot<Long> {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Embedded
    @AttributeOverride(name = "code", column = @Column(name = "area_code", unique = true, nullable = false))
    private AreaCode code;

    @ElementCollection
    @CollectionTable(name = "AIR_CONTROL_AREA_BOUNDARY",
            joinColumns = @JoinColumn(name = "area_id"))
    @AttributeOverrides({
            @AttributeOverride(name = "latitude", column = @Column(name = "latitude")),
            @AttributeOverride(name = "longitude", column = @Column(name = "longitude"))
    })
    private List<Coordinates> boundaryVertices;

    @Embedded
    private FuelCapacity minimumFuelReserve;

    protected AirControlArea() {
        // for ORM only
    }

    /**
     * Cria uma nova Air Control Area validando todas as invariantes de domínio.
     *
     * @param code              o código único da área (ex: EUR01)
     * @param boundaryVertices  os vértices do polígono de fronteira (mínimo 3)
     * @param minimumFuelReserve a reserva mínima de combustível
     */
    public AirControlArea(final AreaCode code, final List<Coordinates> boundaryVertices,
                           final FuelCapacity minimumFuelReserve) {
        Preconditions.nonNull(code, "O código da área é obrigatório.");
        Preconditions.nonNull(boundaryVertices, "Os vértices da fronteira são obrigatórios.");
        Preconditions.ensure(boundaryVertices.size() >= 3,
                "A fronteira geográfica deve ter pelo menos 3 vértices.");
        Preconditions.nonNull(minimumFuelReserve, "A reserva mínima de combustível é obrigatória.");

        this.code = code;
        this.boundaryVertices = new ArrayList<>(boundaryVertices);
        this.minimumFuelReserve = minimumFuelReserve;
    }

    public AreaCode areaCode() {
        return code;
    }

    public List<Coordinates> boundaryVertices() {
        return Collections.unmodifiableList(boundaryVertices);
    }

    /**
     * US052 AC6 — as coordenadas do aeroporto devem pertencer à fronteira desta área.
     */
    public boolean containsCoordinates(final Coordinates coordinates) {
        return geographicBoundary().contains(coordinates);
    }

    public GeographicBoundary geographicBoundary() {
        return new GeographicBoundary(boundaryVertices);
    }

    public FuelCapacity minimumFuelReserve() {
        return minimumFuelReserve;
    }

    @Override
    public boolean sameAs(final Object other) {
        return DomainEntities.areEqual(this, other);
    }

    @Override
    public Long identity() {
        return this.id;
    }

    @Override
    public String toString() {
        return code + " (" + boundaryVertices.size() + " vertices, fuel=" + minimumFuelReserve + ")";
    }
}
