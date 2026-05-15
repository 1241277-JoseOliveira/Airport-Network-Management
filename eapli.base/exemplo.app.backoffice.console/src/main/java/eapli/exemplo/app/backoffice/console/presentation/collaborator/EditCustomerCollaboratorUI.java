package eapli.exemplo.app.backoffice.console.presentation.collaborator;

import eapli.exemplo.collaboratormanagement.application.EditCustomerCollaboratorController;
import eapli.exemplo.collaboratormanagement.dto.CollaboratorDTO;
import eapli.exemplo.collaboratormanagement.dto.CustomerDTO;
import eapli.framework.io.util.Console;
import eapli.framework.presentation.console.AbstractUI;
import eapli.framework.presentation.console.SelectWidget;

@SuppressWarnings("squid:S106")
public class EditCustomerCollaboratorUI extends AbstractUI {

    private final EditCustomerCollaboratorController controller = new EditCustomerCollaboratorController();

    @Override
    protected boolean doShow() {
        final Iterable<CustomerDTO> customers = controller.customersWithActiveCollaborators();
        if (!customers.iterator().hasNext()) {
            System.out.println("Não existem clientes com colaboradores ativos.");
            return false;
        }

        final SelectWidget<CustomerDTO> customerSelector =
                new SelectWidget<>("Selecione o Cliente:", customers);
        customerSelector.show();

        final CustomerDTO selectedCustomer = customerSelector.selectedElement();
        if (selectedCustomer == null) {
            System.out.println("Seleção cancelada.");
            return false;
        }

        final Iterable<CollaboratorDTO> collaborators =
                controller.activeCollaboratorsOfCustomer(selectedCustomer);
        if (!collaborators.iterator().hasNext()) {
            System.out.println("O cliente selecionado não tem colaboradores ativos.");
            return false;
        }

        final SelectWidget<CollaboratorDTO> collaboratorSelector =
                new SelectWidget<>("Selecione o Colaborador:", collaborators);
        collaboratorSelector.show();

        final CollaboratorDTO selected = collaboratorSelector.selectedElement();
        if (selected == null) {
            System.out.println("Seleção cancelada.");
            return false;
        }

        System.out.println("\nValores atuais — email: " + selected.email + " | telefone: " + selected.phoneNumber);
        System.out.println("(Apenas email e telefone podem ser alterados.)\n");

        final String email = Console.readLine("Novo email: ");
        final String phone = Console.readLine("Novo telefone: ");

        try {
            controller.editCollaboratorContact(selectedCustomer, selected.systemUsername, email, phone);
            System.out.println("Contacto do colaborador atualizado com sucesso.");
        } catch (final IllegalArgumentException | IllegalStateException e) {
            System.out.println("[ERROR] " + e.getMessage());
        } catch (final Exception e) {
            System.out.println("Ocorreu um erro inesperado ao atualizar o colaborador.");
        }

        return true;
    }

    @Override
    public String headline() {
        return "Edit Customer's Collaborator (US063)";
    }
}
