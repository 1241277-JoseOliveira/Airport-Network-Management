package eapli.exemplo.app.backoffice.console.presentation.collaborator;

import eapli.exemplo.collaboratormanagement.application.ListCustomerCollaboratorsController;
import eapli.exemplo.collaboratormanagement.dto.CollaboratorDTO;
import eapli.exemplo.collaboratormanagement.dto.CustomerDTO;
import eapli.framework.presentation.console.AbstractUI;
import eapli.framework.presentation.console.SelectWidget;

/**
 * UI para a listagem dos colaboradores de um cliente.
 * Interage apenas com DTOs em vez de entidades ricas, de acordo com as diretrizes
 * para operações de reporting/listagem na disciplina de EAPLI.
 */
public class ListCustomerCollaboratorsUI extends AbstractUI {

    private final ListCustomerCollaboratorsController controller = new ListCustomerCollaboratorsController();

    @Override
    protected boolean doShow() {
        final Iterable<CustomerDTO> customers = controller.customers();

        if (!customers.iterator().hasNext()) {
            System.out.println("Não existem clientes registados com colaboradores na base de dados.");
            return false;
        }

        // Widget de seleção para listar as opções sem recurso a ciclos 'for' manuais na UI.
        final SelectWidget<CustomerDTO> selector = new SelectWidget<>("Selecione o Cliente:", customers);
        selector.show();
        
        final CustomerDTO selectedCustomer = selector.selectedElement();
        if (selectedCustomer == null) {
            System.out.println("Seleção cancelada.");
            return false;
        }

        final Iterable<CollaboratorDTO> collaborators = controller.collaboratorsOfCustomer(selectedCustomer);

        if (!collaborators.iterator().hasNext()) {
            System.out.println("O cliente selecionado não tem colaboradores ativos.");
            return false;
        }

        System.out.println("\n=======================================================");
        System.out.printf("%-15s | %-25s | %-15s | %-30s%n", "USERNAME", "EMAIL", "TELEFONE", "POSIÇÃO");
        System.out.println("======================================================================================");
        
        for (CollaboratorDTO dto : collaborators) {
            System.out.printf("%-15s | %-25s | %-15s | %-30s%n",
                    dto.systemUsername, dto.email, dto.phoneNumber, dto.positionTitle);
        }
        
        System.out.println("=======================================================\n");

        return true;
    }

    @Override
    public String headline() {
        return "List Customer's Collaborators";
    }
}
