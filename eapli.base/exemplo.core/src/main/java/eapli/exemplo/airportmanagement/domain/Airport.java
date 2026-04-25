package eapli.exemplo.airportmanagement.domain;

import eapli.framework.domain.model.AggregateRoot;
import eapli.framework.domain.model.DomainEntities;
import eapli.framework.validations.Preconditions;
import jakarta.persistence.*;

@Entity
@Table(uniqueConstraints = {
        @UniqueConstraint(columnNames = {"iataCode"}),
        @UniqueConstraint(columnNames = {"icaoCode"})
})
public class Airport implements AggregateRoot<IataCode> {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @Embedded
    @AttributeOverride(name = "iataCode", column = @Column(name = "iataCode", unique = true, nullable = false))
    private IataCode iataCode;

    @Embedded
    @AttributeOverride(name = "icaoCode", column = @Column(name = "icaoCode", unique = true, nullable = false))
    private IcaoCode icaoCode;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "airportName", column = @Column(name = "airport_name", nullable = false)),
            @AttributeOverride(name = "town", column = @Column(name = "town", nullable = false)),
            @AttributeOverride(name = "countryCode.code", column = @Column(name = "country_code", nullable = false))
    })
    private AirportLocation location;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "latitude", column = @Column(name = "latitude", nullable = false)),
            @AttributeOverride(name = "longitude", column = @Column(name = "longitude", nullable = false))
    })
    private Coordinates coordinates;

    @Column(name = "elevation_meters", nullable = false)
    private double elevationMeters;

    // Referência a outro Agregado (AirControlArea) pelo seu ID, conforme DDD
    @Column(name = "area_code", nullable = false)
    private String areaCode;

    protected Airport() {
        // for ORM only
    }

    public Airport(IataCode iataCode, IcaoCode icaoCode, AirportLocation location,
                   Coordinates coordinates, double elevationMeters, String areaCode) {
        Preconditions.nonNull(iataCode, "O código IATA é obrigatório.");
        Preconditions.nonNull(icaoCode, "O código ICAO é obrigatório.");
        Preconditions.nonNull(location, "A localização é obrigatória.");
        Preconditions.nonNull(coordinates, "As coordenadas são obrigatórias.");
        Preconditions.nonEmpty(areaCode, "O código da Air Control Area é obrigatório.");
        this.iataCode = iataCode;
        this.icaoCode = icaoCode;
        this.location = location;
        this.coordinates = coordinates;
        this.elevationMeters = elevationMeters;
        this.areaCode = areaCode;
    }

    public IcaoCode icaoCode() {
        return icaoCode;
    }

    public AirportLocation location() {
        return location;
    }

    public Coordinates coordinates() {
        return coordinates;
    }

    public double elevationMeters() {
        return elevationMeters;
    }

    public String areaCode() {
        return areaCode;
    }

    @Override
    public boolean sameAs(Object other) {
        return DomainEntities.areEqual(this, other);
    }

    @Override
    public IataCode identity() {
        return this.iataCode;
    }

    @Override
    public String toString() {
        return iataCode + "/" + icaoCode + " - " + location;
    }
}