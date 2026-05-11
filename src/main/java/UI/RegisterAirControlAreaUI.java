package UI;

import Controllers.RegisterAirControlAreaController;
import Domain.AirControlArea;
import Domain.Coordinates;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class RegisterAirControlAreaUI {
    public void run()
    {
        Scanner sc = new Scanner(System.in);
        int id = CheckInt(sc, "Enter the air control area ID: ");

        System.out.print("Enter the air control area code: ");
        String code = sc.next();

        int numCoords = 0;
        do{
            numCoords = CheckInt(sc, "Enter the number of coordinates for the Geographic Boundaries: ");
            if(numCoords < 3)
                System.out.println("A valid boundary must have at least 3 coordinates!");

        }while(numCoords < 3);
        List<Coordinates> coordinates = new ArrayList<>();

        for(int i = 0; i < numCoords; i++)
        {
            double lat = CheckDouble(sc, "Insert latitude of coordinate " + (i+1) + ": ");
            double lon = CheckDouble(sc, "Insert longitude of coordinate " + (i+1) + ": ");

            Coordinates coordinates1 = new Coordinates(lat, lon);
            coordinates.add(coordinates1);
        }

        double fuel = CheckDouble(sc, "Insert fuel capacity of the air control area: ");

        AirControlArea airControlArea = new AirControlArea(id, code, coordinates, fuel);
        RegisterAirControlAreaController controller = new RegisterAirControlAreaController();
        controller.ResgisterAirControlArea(airControlArea);

        System.out.println("\nAir Control Area registered successfully!\n\n");
    }

    private int CheckInt(Scanner sc, String message)
    {
        int id = 0;
        boolean validID = false;

        do{
            try{
                System.out.print(message);
                id = sc.nextInt();
                validID = true;
            } catch (Exception e) {
                sc.nextLine();
                System.out.println("Insert a number!");
            }
        }while(!validID);

        return id;
    }

    private double CheckDouble(Scanner sc, String message)
    {
        double id = 0;
        boolean validID = false;

        do{
            try{
                System.out.print(message);
                id = sc.nextDouble();
                validID = true;
            } catch (Exception e) {
                sc.nextLine();
                System.out.println("Insert a number!");
            }
        }while(!validID);

        return id;
    }
}
