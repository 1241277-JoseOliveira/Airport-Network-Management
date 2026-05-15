package eapli.exemplo.app.backoffice.console.presentation.collaborator;

import eapli.exemplo.collaboratormanagement.application.DeactivateCustomerCollaboratorController;
import eapli.exemplo.collaboratormanagement.dto.CollaboratorDTO;
import eapli.exemplo.collaboratormanagement.dto.CustomerDTO;
import eapli.framework.domain.repositories.ConcurrencyException;
import eapli.framework.domain.repositories.IntegrityViolationException;
import eapli.framework.presentation.console.AbstractUI;
import eapli.framework.presentation.console.SelectWidget;

@SuppressWarnings("squid:S106")
public class DeactivateCustomerCollaboratorUI extends AbstractUI {

    private final DeactivateCustomerCollaboratorController controller = new DeactivateCustomerCollaboratorController();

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
                new SelectWidget<>("Selecione o Colaborador a desativar:", collaborators);
        collaboratorSelector.show();

        final CollaboratorDTO selectedCollaborator = collaboratorSelector.selectedElement();
        if (selectedCollaborator == null) {
            System.out.println("Seleção cancelada.");
            return false;
        }

        try {
            controller.deactivateCollaborator(selectedCustomer, selectedCollaborator.systemUsername);
            System.out.println("Colaborador desativado com sucesso.");
        } catch (final IllegalArgumentException | IllegalStateException e) {
            System.out.println("[ERROR] " + e.getMessage());
        } catch (final IntegrityViolationException | ConcurrencyException e) {
            System.out.println(
                    "Ocorreu um erro inesperado ao desativar o colaborador. Tente novamente.");
        }

        return true;
    }

    @Override
    public String headline() {
        return "Deactivate Customer's Collaborator (US063)";
    }
}
