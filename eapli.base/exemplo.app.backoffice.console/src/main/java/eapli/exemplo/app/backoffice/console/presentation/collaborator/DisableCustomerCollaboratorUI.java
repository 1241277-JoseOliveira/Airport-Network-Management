package eapli.exemplo.app.backoffice.console.presentation.collaborator;

import eapli.exemplo.collaboratormanagement.application.DisableCustomerCollaboratorController;
import eapli.exemplo.collaboratormanagement.application.ListCustomerCollaboratorsController;
import eapli.exemplo.collaboratormanagement.dto.CollaboratorDTO;
import eapli.exemplo.collaboratormanagement.dto.CustomerDTO;
import eapli.framework.io.util.Console;
import eapli.framework.presentation.console.AbstractUI;
import eapli.framework.presentation.console.SelectWidget;

import java.util.Map;
import java.util.Set;

public class DisableCustomerCollaboratorUI extends AbstractUI {
    private final DisableCustomerCollaboratorController controller = new DisableCustomerCollaboratorController();

    @Override
    protected boolean doShow() {

        System.out.println("=== Disable Customer's Collaborator ===\n");

        try {
            Long collaboratorID = Console.readLong("Enter the collaborator ID: ");
            String customerID = Console.readLine("Enter the customer ID: ");

            Map.Entry<String, Boolean> result = controller.DisableCollaborator(collaboratorID, customerID);

            System.out.println("\n" + result.getKey());

        } catch (Exception e) {
            System.out.println("\n[ERROR] " + e.getMessage());
        }

        return true;
    }

    @Override
    public String headline() {
        return "Disable Customer's Collaborator";
    }
}
