package eapli.exemplo.aircraftmanagement.domain;

import eapli.framework.domain.model.AggregateRoot;
import jakarta.persistence.*;
import java.util.HashSet;
import java.util.Set;

@Entity
// A combinação de Nome e Fabricante tem de ser única
@Table(uniqueConstraints = {@UniqueConstraint(columnNames = {"modelName", "manufacturer"})})
public class AircraftModel implements AggregateRoot<Long> {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @Embedded
    @AttributeOverride(name = "name", column = @Column(name = "modelName", nullable = false))
    private AircraftModelName modelName;

    @Embedded
    @AttributeOverride(name = "manufacturerName", column = @Column(name = "manufacturer", nullable = false))
    private Manufacturer manufacturer;

    @Column(nullable = false, length = 255)
    private String type;

    @Column(nullable = false, length = 255)
    private String motorization;

    @Embedded
    private EmptyWeight emptyWeight;

    @Embedded
    private MaxTakeOffWeight maxTakeOffWeight;

    @Embedded
    private MaxFuelCapacity maxFuelCapacity;

    @Embedded
    private ServiceCeiling serviceCeiling;

    @Embedded
    private CruiseSpeed cruiseSpeed;

    @Embedded
    private WingArea wingArea;

    @Embedded
    private DragCoefficient dragCoefficient; // Cd

    @Embedded
    private LiftCoefficient liftCoefficient; // Cl

    @Embedded
    private MaxPassengerCapacity maxPassengerCapacity;

    // Lista de motores certificados (US055 exige pelo menos 1)
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "AIRCRAFT_MODEL_CERTIFIED_ENGINES", joinColumns = @JoinColumn(name = "AIRCRAFT_MODEL_ID"))
    private Set<EngineModelName> certifiedEngines = new HashSet<>();

    // Adiciona este método para a UI/Controlador usar
    public boolean isEngineCertified(final EngineModelName engineModel) {
        return this.certifiedEngines.contains(engineModel);
    }

    public boolean isEngineCertified(final String engineModel) {
        return isEngineCertified(new EngineModelName(engineModel));
    }

    public Set<EngineModelName> certifiedEngines() {
        return new HashSet<>(this.certifiedEngines);
    }

    /**
     * Certifies an additional engine model for this aircraft model, enforcing type matches.
     */
    public void certifyEngine(final AircraftEngineModel engineModel) {
        if (engineModel == null) {
            throw new IllegalArgumentException("O modelo de motor não pode ser nulo.");
        }
        if (engineModel.type() != motorization()) {
            throw new IllegalArgumentException("O tipo de motor (" + engineModel.type() + ") não coincide com a motorização do modelo de avião (" + motorization() + ").");
        }
        certifyEngine(engineModel.modelName());
    }

    /**
     * Certifies an additional engine model name.
     */
    public void certifyEngine(final EngineModelName engineModelName) {
        if (engineModelName == null) {
            throw new IllegalArgumentException("O nome do modelo de motor não pode ser nulo.");
        }
        if (this.certifiedEngines.contains(engineModelName)) {
            throw new IllegalArgumentException("O motor '" + engineModelName + "' já está certificado para este modelo.");
        }
        this.certifiedEngines.add(engineModelName);
    }

    /**
     * Convenience method to certify engine name as String.
     */
    public void certifyEngine(final String engineModelName) {
        certifyEngine(new EngineModelName(engineModelName));
    }

    /**
     * Decertifies an engine model for this aircraft model.
     */
    public void decertifyEngine(final EngineModelName engineModelName) {
        if (engineModelName == null) {
            throw new IllegalArgumentException("O nome do modelo de motor não pode ser nulo.");
        }
        if (this.certifiedEngines.size() <= 1) {
            throw new IllegalArgumentException("O modelo de avião tem de ter pelo menos um modelo de motor associado.");
        }
        if (!this.certifiedEngines.contains(engineModelName)) {
            throw new IllegalArgumentException("O motor '" + engineModelName + "' não está certificado para este modelo.");
        }
        this.certifiedEngines.remove(engineModelName);
    }

    protected AircraftModel() {
        // Construtor vazio para o JPA
    }

    public AircraftModel(final AircraftModelName modelName, final Manufacturer manufacturer, final AircraftType type,
                         final EngineType motorization, final EmptyWeight emptyWeight, final MaxTakeOffWeight maxTakeOffWeight,
                         final MaxFuelCapacity maxFuelCapacity, final ServiceCeiling serviceCeiling, final CruiseSpeed cruiseSpeed,
                         final WingArea wingArea, final DragCoefficient dragCoefficient, final LiftCoefficient liftCoefficient,
                         final Set<EngineModelName> certifiedEngines, final MaxPassengerCapacity maxPassengerCapacity) {

        // 1. Validar Nome
        if (modelName == null) {
            throw new IllegalArgumentException("O nome do modelo não pode ser nulo.");
        }

        // 2. Validar Fabricante
        if (manufacturer == null) {
            throw new IllegalArgumentException("O fabricante não pode ser nulo.");
        }

        // 3. Validar Motores (A regra principal da US055!)
        if (certifiedEngines == null || certifiedEngines.isEmpty()) {
            throw new IllegalArgumentException("O modelo de avião tem de ter pelo menos um modelo de motor associado.");
        }

        // 4. Validar Atributos Físicos
        if (emptyWeight == null) throw new IllegalArgumentException("O peso vazio não pode ser nulo.");
        if (maxTakeOffWeight == null) throw new IllegalArgumentException("O peso máximo de descolagem não pode ser nulo.");
        if (maxFuelCapacity == null) throw new IllegalArgumentException("A capacidade máxima de combustível não pode ser nula.");
        if (serviceCeiling == null) throw new IllegalArgumentException("O teto de serviço não pode ser nulo.");
        if (cruiseSpeed == null) throw new IllegalArgumentException("A velocidade de cruzeiro não pode ser nula.");
        if (wingArea == null) throw new IllegalArgumentException("A área da asa não pode ser nula.");
        if (dragCoefficient == null) throw new IllegalArgumentException("O coeficiente de arrasto não pode ser nulo.");
        if (liftCoefficient == null) throw new IllegalArgumentException("O coeficiente de sustentação não pode ser nulo.");
        if (maxPassengerCapacity == null) throw new IllegalArgumentException("A capacidade máxima de passageiros não pode ser nula.");

        // 5. Capacidade de passageiros (US070 AC2 — definida no modelo, US055)
        if (type == AircraftType.PASSENGER || type == AircraftType.MIXED) {
            if (maxPassengerCapacity.value() <= 0) {
                throw new IllegalArgumentException(
                        "Passenger/mixed aircraft models must have a maximum passenger capacity greater than zero.");
            }
        } else if (type == AircraftType.CARGO && maxPassengerCapacity.value() < 0) {
            throw new IllegalArgumentException("Maximum passenger capacity cannot be negative.");
        }

        this.modelName = modelName;
        this.manufacturer = manufacturer;
        this.type = type != null ? type.name() : null;
        this.motorization = motorization != null ? motorization.name() : null;
        this.emptyWeight = emptyWeight;
        this.maxTakeOffWeight = maxTakeOffWeight;
        this.maxFuelCapacity = maxFuelCapacity;
        this.serviceCeiling = serviceCeiling;
        this.cruiseSpeed = cruiseSpeed;
        this.wingArea = wingArea;
        this.dragCoefficient = dragCoefficient;
        this.liftCoefficient = liftCoefficient;
        this.certifiedEngines = new HashSet<>(certifiedEngines);
        this.maxPassengerCapacity = maxPassengerCapacity;
    }

    public AircraftType type() {
        return this.type == null ? null : AircraftType.valueOf(this.type);
    }

    public EngineType motorization() {
        return this.motorization == null ? null : EngineType.valueOf(this.motorization);
    }

    public boolean carriesPassengers() {
        return type() == AircraftType.PASSENGER || type() == AircraftType.MIXED;
    }

    @Override
    public boolean sameAs(Object other) {
        if (!(other instanceof AircraftModel)) return false;
        AircraftModel that = (AircraftModel) other;
        return this.modelName.equals(that.modelName) && this.manufacturer.equals(that.manufacturer);
    }

    public AircraftModelName modelName() {
        return this.modelName;
    }

    public Manufacturer manufacturer() {
        return this.manufacturer;
    }

    public EmptyWeight emptyWeight() {
        return this.emptyWeight;
    }

    public MaxTakeOffWeight maxTakeOffWeight() {
        return this.maxTakeOffWeight;
    }

    public MaxFuelCapacity maxFuelCapacity() {
        return this.maxFuelCapacity;
    }

    public ServiceCeiling serviceCeiling() {
        return this.serviceCeiling;
    }

    public CruiseSpeed cruiseSpeed() {
        return this.cruiseSpeed;
    }

    public WingArea wingArea() {
        return this.wingArea;
    }

    public DragCoefficient dragCoefficient() {
        return this.dragCoefficient;
    }

    public LiftCoefficient liftCoefficient() {
        return this.liftCoefficient;
    }

    public MaxPassengerCapacity maxPassengerCapacity() {
        return this.maxPassengerCapacity;
    }

    @Override
    public Long identity() { return this.id; }

    @Override
    public String toString() {
        return modelName + " (" + manufacturer + ")"
                + (carriesPassengers() ? " [max " + maxPassengerCapacity + " pax]" : "");
    }
}