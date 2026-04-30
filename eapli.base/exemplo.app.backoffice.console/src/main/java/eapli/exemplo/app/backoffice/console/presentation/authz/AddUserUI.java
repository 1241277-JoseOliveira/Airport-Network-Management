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
        final String firstName = Console.readLine("Primeiro Nome: ");
        final String lastName = Console.readLine("Último Nome: ");

        // Pequena ajuda visual no terminal
        final String email = Console.readLine("Email (deve ser válido, ex: nome@alsafe.com): ");
        final String phoneNumber = Console.readLine("Número de Telefone: ");

        System.out.println("\n[DICA] A Password deve ter letras maiúsculas, minúsculas, números e um caractere especial (!, @, #).");
        final String password = Console.readLine("Password: ");

        final Set<Role> roles = new HashSet<>();
        roles.add(ExemploRoles.ADMIN);

        try {
            this.theController.addUser(email, password, firstName, lastName, email, phoneNumber, roles);
            System.out.println("\n>>> Utilizador registado com sucesso! <<<");

        } catch (final Exception e) {
            String errorMessage = e.getMessage();

            System.out.println("\n=========================================");
            System.out.println("ERRO AO ADICIONAR UTILIZADOR");

            // Se a framework não enviar mensagem (ou enviar null), mostramos as regras gerais
            if (errorMessage == null || errorMessage.trim().isEmpty() || errorMessage.equals("null")) {
                System.out.println("Os dados introduzidos não cumprem as regras de segurança.");
                System.out.println("-> Verifique se o Email tem um formato válido.");
                System.out.println("-> Verifique se a Password cumpre todos os requisitos exigidos.");
            } else {
                // Se a framework enviar uma mensagem descritiva, mostramos essa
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