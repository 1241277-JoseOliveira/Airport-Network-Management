package eapli.exemplo.airportmanagement.domain;

import eapli.framework.domain.model.ValueObject;
import eapli.framework.validations.Preconditions;
import jakarta.persistence.Embeddable;
import java.util.Objects;

@Embeddable
public class Coordinates implements ValueObject {
    private double latitude;
    private double longitude;

    protected Coordinates() {
        // for ORM only
    }

    public Coordinates(double lat, double lon) {
        Preconditions.ensure(lat >= -90 && lat <= 90, "Latitude deve ser entre -90 e 90.");
        Preconditions.ensure(lon >= -180 && lon <= 180, "Longitude deve ser entre -180 e 180.");
        this.latitude = lat;
        this.longitude = lon;
    }

    public double latitude() {
        return latitude;
    }

    public double longitude() {
        return longitude;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Coordinates other = (Coordinates) o;
        return Double.compare(other.latitude, latitude) == 0
                && Double.compare(other.longitude, longitude) == 0;
    }

    @Override
    public int hashCode() {
        return Objects.hash(latitude, longitude);
    }

    @Override
    public String toString() {
        return String.format("(%f, %f)", latitude, longitude);
    }
}