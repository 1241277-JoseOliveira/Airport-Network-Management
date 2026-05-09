package eapli.exemplo.flightplanmanagement.domain;

import eapli.exemplo.airportmanagement.domain.IataCode;
import eapli.framework.domain.model.ValueObject;
import eapli.framework.validations.Preconditions;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Value Object que encapsula a informação de chegada de um FlightLeg.
 * Contém o aeroporto de chegada (IataCode) e o instante de chegada (data + hora).
 */
@Embeddable
public class ArrivalInfo implements ValueObject {

    @Embedded
    @AttributeOverride(name = "iataCode", column = @Column(name = "arrival_airport"))
    private IataCode airport;

    @Column(name = "arrival_time")
    private LocalDateTime dateTime;

    protected ArrivalInfo() {
        // Construtor protegido para ORM (JPA/Hibernate)
    }

    public ArrivalInfo(final IataCode airport, final LocalDateTime dateTime) {
        Preconditions.nonNull(airport, "O aeroporto de chegada é obrigatório.");
        Preconditions.nonNull(dateTime, "A data/hora de chegada é obrigatória.");
        this.airport = airport;
        this.dateTime = dateTime;
    }

    public IataCode airport() {
        return airport;
    }

    public LocalDateTime dateTime() {
        return dateTime;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ArrivalInfo other = (ArrivalInfo) o;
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
