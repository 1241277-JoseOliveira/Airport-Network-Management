package Repositories;

import Domain.AirControlArea;

import java.util.ArrayList;
import java.util.List;

public class AirControlAreaRepository {
    private List<AirControlArea> airControlAreas;

    public AirControlAreaRepository() {
        airControlAreas = new ArrayList<>();
    }

    public List<AirControlArea> getAirControlAreas(){
        return new ArrayList<>(airControlAreas);
    }

    public void Add(AirControlArea airControlArea)
    {
        airControlAreas.add(airControlArea);
    }
}
