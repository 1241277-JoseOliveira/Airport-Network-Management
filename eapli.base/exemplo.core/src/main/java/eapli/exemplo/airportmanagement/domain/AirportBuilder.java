package eapli.exemplo.airportmanagement.domain;

import eapli.exemplo.aircontrolarea.domain.AreaCode;
import eapli.framework.domain.model.DomainFactory;

public class AirportBuilder implements DomainFactory<Airport> {

    private IataCode iataCode;
    private IcaoCode icaoCode;
    private AirportLocation location;
    private Coordinates coordinates;
    private Elevation elevation;
    private AreaCode areaCode;

    public AirportBuilder withIataCode(String iataCode) {
        this.iataCode = new IataCode(iataCode);
        return this;
    }
    
    public AirportBuilder withIataCode(IataCode iataCode) {
        this.iataCode = iataCode;
        return this;
    }

    public AirportBuilder withIcaoCode(String icaoCode) {
        this.icaoCode = new IcaoCode(icaoCode);
        return this;
    }
    
    public AirportBuilder withIcaoCode(IcaoCode icaoCode) {
        this.icaoCode = icaoCode;
        return this;
    }

    public AirportBuilder withLocation(String name, String town, String countryCode) {
        this.location = new AirportLocation(name, town, new CountryCode(countryCode));
        return this;
    }
    
    public AirportBuilder withLocation(AirportLocation location) {
        this.location = location;
        return this;
    }

    public AirportBuilder withCoordinates(double latitude, double longitude) {
        this.coordinates = new Coordinates(latitude, longitude);
        return this;
    }
    
    public AirportBuilder withCoordinates(Coordinates coordinates) {
        this.coordinates = coordinates;
        return this;
    }

    public AirportBuilder withElevation(double elevationMeters) {
        this.elevation = new Elevation(elevationMeters);
        return this;
    }

    public AirportBuilder withAreaCode(AreaCode areaCode) {
        this.areaCode = areaCode;
        return this;
    }

    @Override
    public Airport build() {
        return new Airport(iataCode, icaoCode, location, coordinates, elevation, areaCode);
    }
}
