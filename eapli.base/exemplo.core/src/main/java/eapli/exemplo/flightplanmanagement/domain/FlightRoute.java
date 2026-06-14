package eapli.exemplo.flightplanmanagement.domain;

import eapli.exemplo.airportmanagement.domain.Airport;
import eapli.framework.domain.model.AggregateRoot;
import eapli.framework.domain.model.ValueObject;
import eapli.framework.validations.Preconditions;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Entity
public class FlightRoute implements ValueObject, AggregateRoot<Long> {
    @Setter
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(nullable = false)
    private Long id;

    private RouteDesignator designator;
    @ManyToOne
    private Airport startAirport;
    @ManyToOne
    private Airport endAirport;

    public FlightRoute() {

    }

    public FlightRoute(RouteDesignator designator, Airport startAirport, Airport endAirport)
    {
        Preconditions.nonNull(designator, "O designador é obrigatório!");
        Preconditions.nonNull(startAirport, "O aeroporto inicial é obrigatório!");
        Preconditions.nonNull(endAirport, "O aeroporto final é obrigatório!");
        this.designator = designator;
        this.startAirport = startAirport;
        this.endAirport = endAirport;
    }

    @Override
    public String toString()
    {
        return designator + " | " + startAirport + " | " + endAirport;
    }

    @Override
    public boolean sameAs(Object other) {
        return other.equals(this);
    }

    @Override
    public Long identity() {
        return id;
    }
}