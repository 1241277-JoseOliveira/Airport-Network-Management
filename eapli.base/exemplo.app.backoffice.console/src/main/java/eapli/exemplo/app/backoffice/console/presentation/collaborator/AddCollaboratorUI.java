package eapli.exemplo.app.backoffice.console.presentation.collaborator;

import eapli.exemplo.collaboratormanagement.application.AddCollaboratorController;
import eapli.exemplo.collaboratormanagement.domain.CustomerType;
import eapli.framework.io.util.Console;
import eapli.framework.presentation.console.AbstractUI;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class AddCollaboratorUI extends AbstractUI {

    private final AddCollaboratorController controller = new AddCollaboratorController();

    @Override
    protected boolean doShow() {
        System.out.println("--- Dados do Sistema (Login) ---");
        final String username = Console.readLine("Username: ");
        final String password = Console.readLine("Password (min 6 chars, 1 Maiúscula, 1 Número): ");
        final String firstName = Console.readLine("Primeiro Nome: ");
        final String lastName = Console.readLine("Último Nome: ");
        final String email = Console.readLine("Email: ");
        final String phone = Console.readLine("Telefone: ");

        System.out.println("\n--- Dados do Colaborador ---");
        System.out.println("1 - Companhia de Transporte Aéreo");
        System.out.println("2 - Área de Controlo Aéreo");
        int opt = Console.readInteger("Tipo de Empregador (1 ou 2): ");
        CustomerType type = (opt == 1) ? CustomerType.AIR_TRANSPORT_COMPANY : CustomerType.AIR_CONTROL_AREA;

        final String employerId = Console.readLine("ID/Código do Empregador (ex: TAP ou A-123): ");
        final String position = Console.readLine("Posição/Cargo na empresa: ");

        System.out.println("Data de expiração da Security Clearance:");
        int year = Console.readInteger("Ano: ");
        int month = Console.readInteger("Mês (1-12): ");
        int day = Console.readInteger("Dia: ");
        LocalDate clearanceDate = LocalDate.of(year, month, day);

        try {
            controller.addCollaborator(username, password, firstName, lastName, email, phone,
                    employerId, type, position, clearanceDate);
            System.out.println("\nColaborador e Utilizador criados com sucesso!");
        } catch (IllegalArgumentException e) {
            String msg = e.getMessage();
            if (msg == null) {
                System.out.println("\nERRO: Dados de entrada inválidos. Certifique-se de que a password cumpre estritamente os requisitos (min 6 chars, 1 Maiúscula, 1 Número) e que não deixou campos obrigatórios vazios.");
            } else {
                System.out.println("\nERRO: " + msg);
            }
        } catch (Exception e) {
            System.out.println("\nERRO ao criar colaborador: " + e.getMessage());
        }

        return false;
    }

    @Override
    public String headline() {
        return "Registar Colaborador de Cliente";
    }
}