package eapli.exemplo.aircraftmanagement.domain;

import eapli.framework.domain.model.ValueObject;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.util.Objects;

@Embeddable
public class AircraftRegistration implements ValueObject, Comparable<AircraftRegistration> {

    @Column(name = "registration_number", nullable = false)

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
    public int compareTo(final AircraftRegistration o) {
        return this.registrationNumber.compareTo(o.registrationNumber);
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        final AircraftRegistration that = (AircraftRegistration) o;
        return Objects.equals(registrationNumber, that.registrationNumber);
    }

    @Override
    public int hashCode() {
        return Objects.hash(registrationNumber);
    }
}