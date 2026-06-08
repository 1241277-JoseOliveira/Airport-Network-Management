package eapli.exemplo.flightplanmanagement.domain;

import eapli.exemplo.airportmanagement.domain.Airport;
import eapli.exemplo.airportmanagement.domain.IataCode;
import eapli.exemplo.infrastructure.persistence.PersistenceContext;
import eapli.framework.domain.model.ValueObject;
import eapli.framework.validations.Preconditions;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Value Object que encapsula a informação de partida de um FlightLeg.
 * Contém o aeroporto de partida (IataCode) e o instante de partida (data + hora).
 */
@Embeddable
public class DepartureInfo implements ValueObject {

    @Embedded
    @AttributeOverride(name = "iataCode", column = @Column(name = "departure_airport"))
    private IataCode airport;

    @Column(name = "departure_time")
    private LocalDateTime dateTime;

    protected DepartureInfo() {
        // Construtor protegido para ORM (JPA/Hibernate)
    }

    public DepartureInfo(final IataCode airport, final LocalDateTime dateTime) {
        Preconditions.nonNull(airport, "O aeroporto de partida é obrigatório.");
        Preconditions.nonNull(dateTime, "A data/hora de partida é obrigatória.");
        this.airport = airport;
        this.dateTime = dateTime;
    }

    public IataCode airport() {
        return airport;
    }

    public Airport fullAirport()
    {
        for(Airport a : PersistenceContext.repositories().airports().findAll())
            if(a.identity().equals(airport))
                return a;

        return null;
    }

    public LocalDateTime dateTime() {
        return dateTime;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        DepartureInfo other = (DepartureInfo) o;
        return Objects.equals(airport, other.airport) && Objects.equals(dateTime, other.dateTime);
    }

    @Override
    public int hashCode() {
        return Objects.hash(airport, dateTime);
    }

    @Override
    public String toString() {
        return airport + " @ " + dateTime;
    }
}
