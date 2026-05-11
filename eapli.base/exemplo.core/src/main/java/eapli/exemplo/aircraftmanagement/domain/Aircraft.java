package eapli.exemplo.aircraftmanagement.domain;

import eapli.exemplo.airportmanagement.domain.CountryCode;
import eapli.exemplo.companymanagement.domain.AirTransportCompany;
import eapli.framework.domain.model.AggregateRoot;
import jakarta.persistence.*;

@Entity
public class Aircraft implements AggregateRoot<AircraftRegistration> {

    @EmbeddedId
    private AircraftRegistration registration;

    @ManyToOne(optional = false)
    private AircraftModel model;

    @ManyToOne(optional = false)
    private AirTransportCompany company;

    private String activeEngine;

    private int firstClassSeats;
    private int businessClassSeats;
    private int economyClassSeats;

    @Embedded
    private CountryCode registrationCountry;

    @Enumerated(EnumType.STRING)
    private OperationalStatus status;

    protected Aircraft() {
        // for ORM
    }

    public Aircraft(AircraftRegistration registration, AircraftModel model, AirTransportCompany company,
                    String activeEngine, int firstClassSeats, int businessClassSeats, int economyClassSeats,
                    CountryCode registrationCountry, OperationalStatus status) {

        if (registration == null || model == null || company == null || registrationCountry == null || status == null) {
            throw new IllegalArgumentException("Os dados base do avião não podem ser nulos.");
        }

        // 1. Validar se o motor escolhido pertence aos motores certificados do Modelo!
        // NOTA: Precisas de criar o método hasEngine(String) na classe AircraftModel!
        /* if (!model.hasEngine(activeEngine)) {
            throw new IllegalArgumentException("O motor escolhido não está certificado para este modelo de avião.");
        }
        */

        // 2. Validar a capacidade de lugares
        int totalSeats = firstClassSeats + businessClassSeats + economyClassSeats;
        // NOTA: Precisas de adicionar a variável maxCapacity ao teu AircraftModel!
        /*
        if (totalSeats > model.getMaxCapacity()) {
            throw new IllegalArgumentException("O número total de lugares excede a capacidade do modelo (" + model.getMaxCapacity() + ").");
        }
        */

        this.registration = registration;
        this.model = model;
        this.company = company;
        this.activeEngine = activeEngine;
        this.firstClassSeats = firstClassSeats;
        this.businessClassSeats = businessClassSeats;
        this.economyClassSeats = economyClassSeats;
        this.registrationCountry = registrationCountry;
        this.status = status;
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
}