package eapli.exemplo.app.backoffice.console.presentation.aircraft;

import eapli.exemplo.aircraftmanagement.domain.AircraftModel;
import eapli.exemplo.pilotmanagement.application.AddPilotController;
import eapli.exemplo.pilotmanagement.domain.Pilot;
import eapli.framework.io.util.Console;
import eapli.framework.presentation.console.AbstractUI;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class AddPilotUI extends AbstractUI {

    private final AddPilotController controller = new AddPilotController();

    @Override
    protected boolean doShow() {
        System.out.println("=== Register New Pilot ===");

        // Dynamic company resolution
        String companyIata = controller.getLoggedInUserCompany();
        if (companyIata != null) {
            System.out.println("Air Transport Company: " + companyIata);
        } else {
            companyIata = Console.readLine("Company IATA Code (e.g. TP, LH): ");
            if (companyIata == null || companyIata.trim().isEmpty()) {
                System.out.println("IATA Code is required.");
                return false;
            }
        }

        String username = "";
        while (true) {
            username = Console.readLine("Username: ");
            if (username == null || username.trim().isEmpty()) {
                System.out.println("Pilot username is required.");
                continue;
            }
            username = username.trim();
            if (controller.isUsernameExists(username)) {
                System.out.println("Username already exists. Please choose another.");
                continue;
            }
            break;
        }

        String password = "";
        while (true) {
            password = Console.readLine("Password (e.g. Pass123!): ");
            if (password == null || password.trim().isEmpty()) {
                System.out.println("Password is required.");
                continue;
            }
            break;
        }

        String firstName = "";
        while (true) {
            firstName = Console.readLine("First Name: ");
            if (firstName == null || firstName.trim().isEmpty()) {
                System.out.println("First name is required.");
                continue;
            }
            break;
        }

        String lastName = "";
        while (true) {
            lastName = Console.readLine("Last Name: ");
            if (lastName == null || lastName.trim().isEmpty()) {
                System.out.println("Last name is required.");
                continue;
            }
            break;
        }

        String email = "";
        while (true) {
            email = Console.readLine("Email: ");
            if (email == null || email.trim().isEmpty()) {
                System.out.println("Email is required.");
                continue;
            }
            email = email.trim();
            if (!controller.isValidEmail(email)) {
                System.out.println("Invalid email format (e.g. pilot@alsafe.com).");
                continue;
            }
            if (controller.isEmailExists(email)) {
                System.out.println("Email already registered in system. Please choose another.");
                continue;
            }
            break;
        }

        String phoneNumber = "";
        while (true) {
            phoneNumber = Console.readLine("Phone: ");
            if (phoneNumber == null || phoneNumber.trim().isEmpty()) {
                System.out.println("Phone number is required.");
                continue;
            }
            phoneNumber = phoneNumber.trim();
            if (!controller.isValidPhone(phoneNumber)) {
                System.out.println("Invalid phone format (e.g. 912345678, +351912345678).");
                continue;
            }
            if (controller.isPhoneExists(phoneNumber)) {
                System.out.println("Phone number already registered in system. Please choose another.");
                continue;
            }
            break;
        }

        // Certified aircraft models selection
        System.out.println("\nAvailable Aircraft Models:");
        final Iterable<AircraftModel> availableModels = controller.getAvailableAircraftModels();
        final List<AircraftModel> modelsList = new ArrayList<>();
        int index = 1;
        for (AircraftModel model : availableModels) {
            modelsList.add(model);
            System.out.println(index + ". " + model.modelName() + " (" + model.manufacturer() + ")");
            index++;
        }

        if (modelsList.isEmpty()) {
            System.out.println("No aircraft models registered. Please register aircraft models first.");
            return false;
        }

        final Set<Long> certifiedModelIds = new HashSet<>();
        boolean exitSelection = false;
        while (!exitSelection) {
            int selectedIdx = Console.readInteger("Select a certified model by number (or 0 to finish): ");
            if (selectedIdx == 0) {
                if (certifiedModelIds.isEmpty()) {
                    System.out.println("The pilot must have at least one certified model.");
                } else {
                    exitSelection = true;
                }
            } else if (selectedIdx > 0 && selectedIdx <= modelsList.size()) {
                certifiedModelIds.add(modelsList.get(selectedIdx - 1).identity());
                System.out.println("Model '" + modelsList.get(selectedIdx - 1).modelName() + "' added.");
            } else {
                System.out.println("Invalid option.");
            }
        }

        try {
            final Pilot pilot = controller.addPilot(username, password, firstName, lastName, email, phoneNumber, companyIata, certifiedModelIds);
            System.out.println("\n>>> Pilot '" + pilot.systemUsername() + "' successfully registered in company '" + companyIata + "'! <<<");
        } catch (Exception e) {
            System.out.println("\nERROR registering pilot: " + e.getMessage());
        }

        return false;
    }

    @Override
    public String headline() {
        return "Register Pilot (US075)";
    }
}
