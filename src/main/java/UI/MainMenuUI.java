package UI;

import java.util.Scanner;

public class MainMenuUI {

    public void ShowMainMenu()
    {
        Scanner scanner = new Scanner(System.in);
        int option;

        do {
            System.out.println("=========== Menu ===========");
            System.out.println("1. Register Air Control Area");
            System.out.print("Select an option: ");
            option = readOption(scanner);

            switch (option) {
                case 1 -> AirControlArea();
                case 0 -> System.out.println("Exiting program...");
                default -> System.out.println("Invalid option. Please try again.");
            }

        } while (option != 0);
    }

    private int readOption(Scanner scanner) {
        while (!scanner.hasNextInt()) {
            System.out.println("Please enter a valid number.");
            scanner.nextLine();
            System.out.print("Select an option: ");
        }
        int option = scanner.nextInt();
        scanner.nextLine();
        return option;
    }

    public void AirControlArea()
    {
        RegisterAirControlAreaUI registerAirControlAreaUI = new RegisterAirControlAreaUI();
        registerAirControlAreaUI.run();
    }
}
