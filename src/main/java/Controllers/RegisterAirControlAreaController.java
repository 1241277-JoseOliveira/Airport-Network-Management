package Controllers;

import Domain.AirControlArea;
import Repositories.AirControlAreaRepository;
import Repositories.Repositories;

public class RegisterAirControlAreaController {

    public void ResgisterAirControlArea(AirControlArea airControlArea)
    {
        AirControlAreaRepository airControlAreaRepository = Repositories.getInstance().getAirControlAreaRepository();
        airControlAreaRepository.Add(airControlArea);
    }

}
