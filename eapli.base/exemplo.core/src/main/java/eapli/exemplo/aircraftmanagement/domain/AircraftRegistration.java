package eapli.exemplo.aircraftmanagement.domain;

import eapli.framework.domain.model.ValueObject;
import jakarta.persistence.Embeddable;

@Embeddable
public class AircraftRegistration implements ValueObject, Comparable<AircraftRegistration> {

    private String registrationNumber;

    protected AircraftRegistration() {
        // for ORM
    }

    public AircraftRegistration(final String registrationNumber) {
        if (registrationNumber == null || registrationNumber.trim().isEmpty()) {
            throw new IllegalArgumentException("A matrícula do avião não pode ser nula ou vazia.");
        }
        this.registrationNumber = registrationNumber;
    }

    @Override
    public String toString() {
        return this.registrationNumber;
    }

    @Override
    public int compareTo(AircraftRegistration o) {
        return this.registrationNumber.compareTo(o.registrationNumber);
    }
}