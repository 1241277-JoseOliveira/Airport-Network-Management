package eapli.exemplo.app.backoffice.console.presentation.aircontrolarea;

import java.util.Scanner;

public class ValidateTypes {

    public static int CheckInt(Scanner sc, String message)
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

    public static double CheckDouble(Scanner sc, String message) {
        double id = 0;
        boolean validID = false;

        do {
            try {
                System.out.print(message);
                id = sc.nextDouble();
                validID = true;
            } catch (Exception e) {
                sc.nextLine();
                System.out.println("Insert a number!");
            }
        } while (!validID);

        return id;
    }
}
