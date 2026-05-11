package eapli.exemplo.app.backoffice.console.presentation.authz;

import java.util.HashSet;
import java.util.Set;

import eapli.exemplo.usermanagement.application.AddUserController;
import eapli.exemplo.usermanagement.domain.ExemploRoles;
import eapli.framework.infrastructure.authz.domain.model.Role;
import eapli.framework.io.util.Console;
import eapli.framework.presentation.console.AbstractUI;

public class AddUserUI extends AbstractUI {

    private final AddUserController theController = new AddUserController();

    @Override
    protected boolean doShow() {
        // Pede o username explicitamente
        final String username = Console.readLine("Username: ");
        final String firstName = Console.readLine("Primeiro Nome: ");
        final String lastName = Console.readLine("Último Nome: ");
        final String email = Console.readLine("Email (deve ser válido, ex: nome@alsafe.com): ");

        System.out.println("\n[DICA] A Password deve ter letras maiúsculas, minúsculas, números e um caractere especial (!, @, #).");
        final String password = Console.readLine("Password: ");

        final Set<Role> roles = new HashSet<>();
        roles.add(ExemploRoles.ADMIN);

        try {
            // Agora sim, chamamos a função com os 6 parâmetros exatos que o controlador pede!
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