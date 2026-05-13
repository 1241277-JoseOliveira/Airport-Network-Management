package eapli.exemplo.app.backoffice.console.presentation.aircontrolarea;

import eapli.exemplo.aircontrolarea.domain.AirControlArea;
import eapli.exemplo.aircontrolarea.application.RegisterAirControlAreaController;
import eapli.exemplo.airportmanagement.domain.Coordinates;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class RegisterAirControlAreaUI {
    public void run()
    {
        Scanner sc = new Scanner(System.in);
        int id = ValidateTypes.CheckInt(sc, "Enter the air control area ID: ");

        System.out.print("Enter the air control area code: ");
        String code = sc.next();

        int numCoords;
        do{
            numCoords = ValidateTypes.CheckInt(sc, "Enter the number of coordinates for the Geographic Boundaries: ");
            if(numCoords < 3)
                System.out.println("A valid boundary must have at least 3 coordinates!");

        }while(numCoords < 3);
        List<Coordinates> coordinates = new ArrayList<>();

        for(int i = 0; i < numCoords; i++)
        {
            double lat = ValidateTypes.CheckDouble(sc, "Insert latitude of coordinate " + (i+1) + ": ");
            double lon = ValidateTypes.CheckDouble(sc, "Insert longitude of coordinate " + (i+1) + ": ");

            Coordinates coordinates1 = new Coordinates(lat, lon);
            coordinates.add(coordinates1);
        }

        double fuel = ValidateTypes.CheckDouble(sc, "Insert fuel capacity of the air control area: ");

        AirControlArea airControlArea = new AirControlArea(id, code, coordinates, fuel);
        RegisterAirControlAreaController controller = new RegisterAirControlAreaController();
        controller.ResgisterAirControlArea(airControlArea);

        System.out.println("\nAir Control Area registered successfully!\n\n");
    }
}
