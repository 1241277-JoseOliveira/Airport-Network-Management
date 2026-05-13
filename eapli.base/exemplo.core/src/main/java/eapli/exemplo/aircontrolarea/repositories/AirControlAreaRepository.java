package eapli.exemplo.aircontrolarea.repositories;

import eapli.exemplo.aircontrolarea.domain.AirControlArea;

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
