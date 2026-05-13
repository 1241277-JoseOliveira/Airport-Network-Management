package eapli.exemplo.aircontrolarea.domain;

import java.util.List;
import eapli.exemplo.airportmanagement.domain.Coordinates;

public class AirControlArea {
    private int id;
    private String code;
    private List<Coordinates> geographicBoundaries;
    private double fuelCapacity;

    public AirControlArea(int id, String code, List<Coordinates> geographicBoundaries, double fuelCapacity)
    {
        this.id = id;
        this.code = code;
        this.geographicBoundaries = geographicBoundaries;
        this.fuelCapacity = fuelCapacity;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public List<Coordinates> getGeographicBoundaries() {
        return geographicBoundaries;
    }

    public void setGeographicBoundaries(List<Coordinates> geographicBoundaries) {
        this.geographicBoundaries = geographicBoundaries;
    }

    public double getFuelCapacity() {
        return fuelCapacity;
    }

    public void setFuelCapacity(double fuelCapacity) {
        this.fuelCapacity = fuelCapacity;
    }
}
