package eapli.exemplo.app.backoffice.console.presentation.authz;

import java.util.HashSet;
import java.util.Set;

import eapli.exemplo.usermanagement.application.AddUserController;
import eapli.exemplo.usermanagement.domain.AlSafeRoles;
import eapli.framework.infrastructure.authz.domain.model.Role;
import eapli.framework.io.util.Console;
import eapli.framework.presentation.console.AbstractUI;

public class AddUserUI extends AbstractUI {

    private final AddUserController theController = new AddUserController();

    @Override
    protected boolean doShow() {
        System.out.println("=== Registar Novo Utilizador do Backoffice ===");

        String username = "";
        while (true) {
            username = Console.readLine("Username: ");
            if (username == null || username.trim().isEmpty()) {
                System.out.println("O username é obrigatório.");
                continue;
            }
            username = username.trim();
            if (theController.isUsernameExists(username)) {
                System.out.println("Aviso: Já existe um utilizador com esse username. Por favor, escolha outro.");
                continue;
            }
            break;
        }

        String firstName = "";
        while (true) {
            firstName = Console.readLine("Primeiro Nome: ");
            if (firstName == null || firstName.trim().isEmpty()) {
                System.out.println("O primeiro nome é obrigatório.");
                continue;
            }
            break;
        }

        String lastName = "";
        while (true) {
            lastName = Console.readLine("Último Nome: ");
            if (lastName == null || lastName.trim().isEmpty()) {
                System.out.println("O último nome é obrigatório.");
                continue;
            }
            break;
        }

        String email = "";
        while (true) {
            email = Console.readLine("Email (deve ser válido, ex: nome@alsafe.com): ");
            if (email == null || email.trim().isEmpty()) {
                System.out.println("O email é obrigatório.");
                continue;
            }
            email = email.trim();
            if (!theController.isValidEmail(email)) {
                System.out.println("Aviso: Formato de email inválido. Por favor, insira um email válido.");
                continue;
            }
            if (theController.isEmailExists(email)) {
                System.out.println("Aviso: Já existe um utilizador registado com esse email. Por favor, escolha outro.");
                continue;
            }
            break;
        }

        System.out.println("\n[DICA] A Password deve ter letras maiúsculas, minúsculas, números e um caractere especial (!, @, #).");
        String password = "";
        while (true) {
            password = Console.readLine("Password: ");
            if (password == null || password.trim().isEmpty()) {
                System.out.println("A password é obrigatória.");
                continue;
            }
            break;
        }

        final Set<Role> roles = new HashSet<>();
        final Role[] availableRoles = AlSafeRoles.nonUserValues();
        boolean finishedRoles = false;
        while (!finishedRoles) {
            System.out.println("\nSelecione um papel (role) para o utilizador:");
            for (int i = 0; i < availableRoles.length; i++) {
                System.out.printf("%d. %s\n", i + 1, availableRoles[i].toString());
            }
            System.out.println("0. Terminar seleção de papéis");
            int option = Console.readInteger("Opção: ");
            if (option == 0) {
                if (roles.isEmpty()) {
                    System.out.println("O utilizador deve ter pelo menos um papel.");
                } else {
                    finishedRoles = true;
                }
            } else if (option > 0 && option <= availableRoles.length) {
                Role selectedRole = availableRoles[option - 1];
                if (roles.add(selectedRole)) {
                    System.out.printf("Papel %s adicionado.\n", selectedRole.toString());
                } else {
                    System.out.printf("O papel %s já foi selecionado.\n", selectedRole.toString());
                }
            } else {
                System.out.println("Opção inválida.");
            }
        }

        try {
            this.theController.addUser(username, password, firstName, lastName, email, roles);
            System.out.println("\n>>> Utilizador registado com sucesso! <<<");

        } catch (final Exception e) {
            String errorMessage = e.getMessage();

            System.out.println("\n=========================================");
            System.out.println("ERRO AO ADICIONAR UTILIZADOR");

            if (errorMessage == null || errorMessage.trim().isEmpty() || errorMessage.equals("null")) {
                System.out.println("Os dados introduzidos não cumprem as regras de segurança.");
                System.out.println("-> Verifique se o Email tem um formato válido.");
                System.out.println("-> Verifique se a Password cumpre todos os requisitos exigidos.");
            } else {
                System.out.println(errorMessage);
            }
            System.out.println("=========================================\n");
        }

        return false;
    }

    @Override
    public String headline() {
        return "Adicionar Novo Utilizador (AlSafe)";
    }
}