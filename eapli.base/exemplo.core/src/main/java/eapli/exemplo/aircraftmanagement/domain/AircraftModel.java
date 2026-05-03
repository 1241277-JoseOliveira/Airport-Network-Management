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

    @Enumerated(EnumType.STRING)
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

    // Lista de motores certificados (US055 exige pelo menos 1)[cite: 1]
    @ElementCollection
    private Set<String> certifiedEngines = new HashSet<>();

    protected AircraftModel() {
        // Construtor vazio para o JPA
    }

    public AircraftModel(String modelName, String manufacturer, AircraftType type, String motorization,
                         double emptyWeight, double maxTakeOffWeight, double maxFuelCapacity,
                         double serviceCeiling, double cruiseSpeed, double wingArea,
                         double dragCoefficient, double liftCoefficient, Set<String> certifiedEngines) {

        if (modelName == null || manufacturer == null || certifiedEngines == null || certifiedEngines.isEmpty()) {
            throw new IllegalArgumentException("Nome, Fabricante e pelo menos 1 motor são obrigatórios.");
        }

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
        this.certifiedEngines = certifiedEngines;
    }

    @Override
    public boolean sameAs(Object other) {
        if (!(other instanceof AircraftModel)) return false;
        AircraftModel that = (AircraftModel) other;
        return this.modelName.equals(that.modelName) && this.manufacturer.equals(that.manufacturer);
    }

    @Override
    public Long identity() { return this.id; }
}