package eapli.exemplo.aircraftmanagement.domain;

import eapli.exemplo.airportmanagement.domain.CountryCode;
import eapli.exemplo.companymanagement.domain.AirTransportCompany;
import eapli.framework.domain.model.AggregateRoot;
import jakarta.persistence.*;
import lombok.Getter;

@Entity
public class Aircraft implements AggregateRoot<AircraftRegistration> {

    @EmbeddedId
    private AircraftRegistration registration;

    @ManyToOne(optional = false)
    private AircraftModel model;

    @ManyToOne(optional = false)
    private AirTransportCompany company;

    @Embedded
    @AttributeOverride(name = "name", column = @Column(name = "activeEngine", nullable = false))
    @Getter
    private EngineModelName activeEngine;

    private int firstClassSeats;
    private int businessClassSeats;
    private int economyClassSeats;

    @Embedded
    private CountryCode registrationCountry;

    @Column(length = 255)
    private String status;

    protected Aircraft() {
        // for ORM
    }

    public Aircraft(AircraftRegistration registration, AircraftModel model, AirTransportCompany company,
                    EngineModelName activeEngine, int firstClassSeats, int businessClassSeats, int economyClassSeats,
                    CountryCode registrationCountry, OperationalStatus status) {

        if (registration == null || model == null || company == null || registrationCountry == null || status == null || activeEngine == null) {
            throw new IllegalArgumentException("Base data cannot be null.");
        }

        // Verifica se o motor escolhido pertence ao modelo
        if (!model.isEngineCertified(activeEngine)) {
            throw new IllegalArgumentException("The engine '" + activeEngine + "' is not certified for this model.");
        }

        // Valida capacidade de lugares
        final int totalSeats = firstClassSeats + businessClassSeats + economyClassSeats;
        if (firstClassSeats < 0 || businessClassSeats < 0 || economyClassSeats < 0) {
            throw new IllegalArgumentException("Seat counts cannot be negative.");
        }
        if (model.carriesPassengers()) {
            if (totalSeats > model.maxPassengerCapacity().value()) {
                throw new IllegalArgumentException("Total seats (" + totalSeats + ") exceed the model's maximum capacity (" + model.maxPassengerCapacity().value() + ").");
            }
        } else if (totalSeats > 0) {
            throw new IllegalArgumentException("Cargo aircraft models cannot have passenger seats configured.");
        }

        // Se passar, atribui os valores
        this.registration = registration;
        this.model = model;
        this.company = company;
        this.activeEngine = activeEngine;
        this.firstClassSeats = firstClassSeats;
        this.businessClassSeats = businessClassSeats;
        this.economyClassSeats = economyClassSeats;
        this.registrationCountry = registrationCountry;
        this.status = status != null ? status.name() : null;
    }

    @Override
    public boolean sameAs(Object other) {
        if (!(other instanceof Aircraft)) return false;
        return this.identity().equals(((Aircraft) other).identity());
    }

    @Override
    public AircraftRegistration identity() {
        return this.registration;
    }

    public AircraftRegistration registration() {
        return registration;
    }

    public AirTransportCompany company() {
        return company;
    }

    public OperationalStatus status() {
        return this.status == null ? null : OperationalStatus.valueOf(this.status);
    }

    public boolean isRetired() {
        return status() == OperationalStatus.RETIRED;
    }

    public void ensureOperationalForNewFlight() {
        if (isRetired()) {
            throw new IllegalStateException("It is not possible to create flights for a retired aircraft.");
        }
    }

    public void retire() {
        if (isRetired()) {
            throw new IllegalStateException("Aircraft is already retired.");
        }
        this.status = OperationalStatus.RETIRED.name();
    }

    @Override
    public String toString()
    {
        return "Registration: " + registration + " | Model: " + model + " | Company: " + company + " | Status: " + status;
    }
}