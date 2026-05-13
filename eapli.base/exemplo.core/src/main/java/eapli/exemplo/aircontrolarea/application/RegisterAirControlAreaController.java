package eapli.exemplo.aircontrolarea.application;

import eapli.exemplo.aircontrolarea.domain.AirControlArea;
import eapli.exemplo.aircontrolarea.repositories.AirControlAreaRepository;

public class RegisterAirControlAreaController {

    public void ResgisterAirControlArea(AirControlArea airControlArea)
    {
        AirControlAreaRepository airControlAreaRepository = Repositories.getInstance().getAirControlAreaRepository();
        airControlAreaRepository.Add(airControlArea);
    }

}
