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

    @Column(nullable = false)
    private String modelName;

    @Column(nullable = false)
    private String manufacturer;

    @jakarta.persistence.Convert(converter = AircraftTypeConverter.class)
    @Column(nullable = false, columnDefinition = "VARCHAR(255)")
    private AircraftType type;

    private String motorization;
    private double emptyWeight;
    private double maxTakeOffWeight;
    private double maxFuelCapacity;
    private double serviceCeiling;
    private double cruiseSpeed;
    private double wingArea;
    private double dragCoefficient; // Cd
    private double liftCoefficient; // Cl

    private int maxPassengerCapacity;

    // Lista de motores certificados (US055 exige pelo menos 1)[cite: 1]
    // No AircraftModel.java
    @ElementCollection(fetch = FetchType.EAGER) // Garante que os motores são carregados
    private Set<String> certifiedEngines = new HashSet<>();

    // Adiciona este método para a UI/Controlador usar
    public boolean isEngineCertified(String engineModel) {
        return this.certifiedEngines.contains(engineModel);
    }

    public Set<String> certifiedEngines() {
        return new HashSet<>(this.certifiedEngines);
    }

    /**
     * Certifies an additional engine model for this aircraft model.
     */
    public void certifyEngine(final String engineModelName) {
        if (engineModelName == null || engineModelName.trim().isEmpty()) {
            throw new IllegalArgumentException("O nome do modelo de motor não pode ser nulo ou vazio.");
        }
        if (this.certifiedEngines.contains(engineModelName)) {
            throw new IllegalArgumentException("O motor '" + engineModelName + "' já está certificado para este modelo.");
        }
        this.certifiedEngines.add(engineModelName);
    }

    protected AircraftModel() {
        // Construtor vazio para o JPA
    }

    public AircraftModel(String modelName, String manufacturer, AircraftType type, String motorization,
                         double emptyWeight, double maxTakeOffWeight, double maxFuelCapacity,
                         double serviceCeiling, double cruiseSpeed, double wingArea,
                         double dragCoefficient, double liftCoefficient, Set<String> certifiedEngines,
                         int maxPassengerCapacity) {

        // 1. Validar Nome
        if (modelName == null || modelName.trim().isEmpty()) {
            throw new IllegalArgumentException("O nome do modelo não pode ser nulo ou vazio.");
        }
        if (modelName.trim().length() > 8) {
            throw new IllegalArgumentException("O nome do modelo não pode exceder 8 caracteres.");
        }

        // 2. Validar Fabricante
        if (manufacturer == null || manufacturer.trim().isEmpty()) {
            throw new IllegalArgumentException("O fabricante não pode ser nulo ou vazio.");
        }

        // 3. Validar Motores (A regra principal da US055!)
        if (certifiedEngines == null || certifiedEngines.isEmpty()) {
            throw new IllegalArgumentException("O modelo de avião tem de ter pelo menos um modelo de motor associado.");
        }

        // 4. Capacidade de passageiros (US070 AC2 — definida no modelo, US055)
        if (type == AircraftType.PASSENGER || type == AircraftType.MIXED) {
            if (maxPassengerCapacity <= 0) {
                throw new IllegalArgumentException(
                        "Passenger/mixed aircraft models must have a maximum passenger capacity greater than zero.");
            }
        } else if (type == AircraftType.CARGO && maxPassengerCapacity < 0) {
            throw new IllegalArgumentException("Maximum passenger capacity cannot be negative.");
        }

        // Guardar as variáveis todas
        this.modelName = modelName;
        this.manufacturer = manufacturer;
        this.type = type;
        this.motorization = motorization;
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
        return this.type;
    }

    public boolean carriesPassengers() {
        return type == AircraftType.PASSENGER || type == AircraftType.MIXED;
    }

    @Override
    public boolean sameAs(Object other) {
        if (!(other instanceof AircraftModel)) return false;
        AircraftModel that = (AircraftModel) other;
        return this.modelName.equals(that.modelName) && this.manufacturer.equals(that.manufacturer);
    }

    public String modelName() {
        return this.modelName;
    }

    public String manufacturer() {
        return this.manufacturer;
    }

    public int maxPassengerCapacity() {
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