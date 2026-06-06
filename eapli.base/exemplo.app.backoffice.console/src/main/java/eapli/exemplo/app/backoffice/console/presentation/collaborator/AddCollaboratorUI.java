package eapli.exemplo.app.backoffice.console.presentation.collaborator;

import eapli.exemplo.collaboratormanagement.application.AddCollaboratorController;
import eapli.exemplo.collaboratormanagement.domain.CustomerType;
import eapli.framework.io.util.Console;
import eapli.framework.presentation.console.AbstractUI;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class AddCollaboratorUI extends AbstractUI {

    private final AddCollaboratorController controller = new AddCollaboratorController();

    @Override
    protected boolean doShow() {
        System.out.println("+= Register Customer's Collaborator ============================================+");

        System.out.println("\n--- System Account Data (Login) ---");
        
        String username = "";
        while (true) {
            username = Console.readLine("Username: ");
            if (username == null || username.trim().isEmpty()) {
                System.out.println("Username is required.");
                continue;
            }
            username = username.trim();
            if (controller.isUsernameExists(username)) {
                System.out.println("Warning: A user with this username already exists. Please choose another one.");
                continue;
            }
            break;
        }

        String password = "";
        while (true) {
            password = Console.readLine("Password (min 6 chars, 1 uppercase letter, 1 number): ");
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
                System.out.println("Warning: Invalid email format. Please enter a valid email.");
                continue;
            }
            if (controller.isEmailExists(email)) {
                System.out.println("Warning: A user with this email is already registered. Please choose another one.");
                continue;
            }
            break;
        }

        String phone = "";
        while (true) {
            phone = Console.readLine("Phone: ");
            if (phone == null || phone.trim().isEmpty()) {
                System.out.println("Phone is required.");
                continue;
            }
            phone = phone.trim();
            if (!controller.isValidPhone(phone)) {
                System.out.println("Warning: Invalid phone format (must have between 9 and 15 digits and can start with +).");
                continue;
            }
            if (controller.isPhoneExists(phone)) {
                System.out.println("Warning: A user with this phone is already registered. Please choose another one.");
                continue;
            }
            break;
        }

        System.out.println("\n--- Collaborator Details ---");
        System.out.println("1 - Air Transport Company");
        System.out.println("2 - Air Control Area");
        int opt = 0;
        while (true) {
            opt = Console.readInteger("Employer Type (1 or 2): ");
            if (opt == 1 || opt == 2) {
                break;
            }
            System.out.println("Invalid option. Choose 1 or 2.");
        }
        CustomerType type = (opt == 1) ? CustomerType.AIR_TRANSPORT_COMPANY : CustomerType.AIR_CONTROL_AREA;

        String employerId = "";
        Iterable<eapli.exemplo.collaboratormanagement.dto.CustomerDTO> customers = (type == CustomerType.AIR_TRANSPORT_COMPANY) 
                ? controller.getAirTransportCompanies() 
                : controller.getAirControlAreas();

        if (!customers.iterator().hasNext()) {
            System.out.println("\nNão existem clientes (Customer) registados para a opção selecionada.");
            return false;
        }

        final eapli.framework.presentation.console.SelectWidget<eapli.exemplo.collaboratormanagement.dto.CustomerDTO> selector = 
                new eapli.framework.presentation.console.SelectWidget<>("Selecione o Cliente:", customers);
        selector.show();
        
        final eapli.exemplo.collaboratormanagement.dto.CustomerDTO selectedCustomer = selector.selectedElement();
        if (selectedCustomer == null) {
            System.out.println("Seleção cancelada.");
            return false;
        }
        
        employerId = selectedCustomer.referenceId;

        final Set<String> availablePositions = controller.getExistingPositions();
        final List<String> positionsList = new ArrayList<>(availablePositions);
        String position = "";
        while (true) {
            System.out.println("\nAvailable positions/roles in the system:");
            int idx = 1;
            for (String pos : positionsList) {
                System.out.printf("%d. %s\n", idx, pos);
                idx++;
            }
            System.out.println("0. Enter a custom position/role");
            int option = Console.readInteger("Select an option: ");
            if (option == 0) {
                position = Console.readLine("Enter the position/role in the company: ");
                if (position == null || position.trim().isEmpty()) {
                    System.out.println("Position/role cannot be empty.");
                    continue;
                }
                position = position.trim();
                break;
            } else if (option > 0 && option <= positionsList.size()) {
                position = positionsList.get(option - 1);
                break;
            } else {
                System.out.println("Invalid option.");
            }
        }

        LocalDate clearanceDate = null;
        while (true) {
            String dateStr = Console.readLine("\nSecurity Clearance expiration date (format YYYY-MM-DD): ");
            if (dateStr == null || dateStr.trim().isEmpty()) {
                System.out.println("Expiration date is required.");
                continue;
            }
            try {
                LocalDate parsedDate = LocalDate.parse(dateStr.trim(), DateTimeFormatter.ISO_LOCAL_DATE);
                if (parsedDate.isBefore(LocalDate.now())) {
                    System.out.println("Warning: Expiration date cannot be in the past (must be today or in the future).");
                    continue;
                }
                clearanceDate = parsedDate;
                break;
            } catch (Exception e) {
                System.out.println("Invalid date format. Please use YYYY-MM-DD format (e.g., 2028-12-31).");
            }
        }

        try {
            controller.addCollaborator(username, password, firstName, lastName, email, phone,
                    employerId, type, position, clearanceDate);
            System.out.println("\nCollaborator and User successfully created!");
        } catch (IllegalArgumentException e) {
            String msg = e.getMessage();
            if (msg == null) {
                System.out.println("\nERROR: Invalid input data. Make sure the password meets the requirements (min 6 chars, 1 uppercase, 1 number) and that no required fields were left empty.");
            } else {
                System.out.println("\nERROR: " + msg);
            }
        } catch (Exception e) {
            System.out.println("\nERROR creating collaborator: " + e.getMessage());
            e.printStackTrace();
        }

        return false;
    }

    @Override
    public String headline() {
        return "Register Customer's Collaborator";
    }
}