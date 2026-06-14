package eapli.exemplo.flightmanagement.domain;

import eapli.exemplo.aircraftmanagement.domain.Aircraft;
import eapli.exemplo.flightplanmanagement.domain.FlightRoute;
import eapli.framework.domain.model.AggregateRoot;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(name = "FLIGHT")
public class Flight implements AggregateRoot<Long> {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private Aircraft aircraft;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private FlightStatus status;

    @Column(nullable = false, length = 8192)
    private FlightRoute route;

    @Column(nullable = false)
    private LocalDateTime scheduledDeparture;

    protected Flight() {
        // for ORM
    }

    public Flight(final Aircraft aircraft, final FlightRoute route, final LocalDateTime scheduledDeparture) {
        if (aircraft == null) {
            throw new IllegalArgumentException("Aircraft is required.");
        }
        if (route == null) {
            throw new IllegalArgumentException("Route is required.");
        }
        if (scheduledDeparture == null) {
            throw new IllegalArgumentException("Scheduled departure is required.");
        }
        aircraft.ensureOperationalForNewFlight();
        this.aircraft = aircraft;
        this.route = route;
        this.scheduledDeparture = scheduledDeparture;
        this.status = FlightStatus.PENDING;
    }

    public Aircraft aircraft() {
        return aircraft;
    }

    public FlightStatus status() {
        return status;
    }

    public void changeStatus(FlightStatus newStatus) {
        this.status = newStatus;
    }

    public FlightRoute flightRoute() {return route;}

    public LocalDateTime scheduledDeparture() {
        return scheduledDeparture;
    }

    public boolean isPending() {
        return status == FlightStatus.PENDING;
    }

    @Override
    public boolean sameAs(final Object other) {
        if (!(other instanceof Flight)) {
            return false;
        }
        final Flight that = (Flight) other;
        return Objects.equals(this.id, that.id);
    }

    @Override
    public Long identity() {
        return id;
    }
}
