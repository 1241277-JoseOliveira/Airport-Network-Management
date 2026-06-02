package eapli.exemplo.aircraftmanagement.domain;

import eapli.framework.domain.model.AggregateRoot;
import jakarta.persistence.*;

@Entity
@Table(uniqueConstraints = {@UniqueConstraint(columnNames = {"modelName", "manufacturerName"})})
public class AircraftEngineModel implements AggregateRoot<Long> {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @Embedded
    @AttributeOverride(name = "name", column = @Column(name = "modelName", nullable = false))
    private EngineModelName modelName;

    @Embedded
    @AttributeOverride(name = "manufacturerName", column = @Column(name = "manufacturerName", nullable = false))
    private Manufacturer manufacturer;

    @Column(nullable = false, length = 255)
    private String type;

    @Embedded
    private Power power;

    @Column(nullable = false, length = 255)
    private String fuelType;

    @Embedded
    private Efficiency efficiency;

    protected AircraftEngineModel() {
        // for ORM
    }

    public AircraftEngineModel(EngineModelName modelName, Manufacturer manufacturer, EngineType type,
                               Power power, EngineFuelType fuelType, Efficiency efficiency) {
        if (modelName == null || manufacturer == null || type == null || power == null || fuelType == null || efficiency == null) {
            throw new IllegalArgumentException("Aircraft Engine Model parameters cannot be null.");
        }

        this.modelName = modelName;
        this.manufacturer = manufacturer;
        this.type = type != null ? type.name() : null;
        this.power = power;
        this.fuelType = fuelType != null ? fuelType.name() : null;
        this.efficiency = efficiency;
    }

    public EngineModelName modelName() {
        return this.modelName;
    }

    public Manufacturer manufacturer() {
        return this.manufacturer;
    }

    public EngineType type() {
        return this.type == null ? null : EngineType.valueOf(this.type);
    }

    public Power power() {
        return this.power;
    }

    public EngineFuelType fuelType() {
        return this.fuelType == null ? null : EngineFuelType.valueOf(this.fuelType);
    }

    public Efficiency efficiency() {
        return this.efficiency;
    }

    @Override
    public boolean sameAs(Object other) {
        if (!(other instanceof AircraftEngineModel)) return false;
        AircraftEngineModel that = (AircraftEngineModel) other;
        if (this == that) return true;
        return this.modelName.equals(that.modelName) && this.manufacturer.equals(that.manufacturer);
    }

    @Override
    public Long identity() {
        return this.id;
    }
}
