package eapli.exemplo.app.backoffice.console.presentation.authz;

import eapli.exemplo.usermanagement.application.ListBackofficeUsersController;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;
import eapli.framework.visitor.Visitor;

@SuppressWarnings("squid:S106")
public class BackofficeUserPrinter implements Visitor<SystemUser> {

    @Override
    public void visit(final SystemUser visitee) {
        System.out.printf("%-12s%-20s%-20s%-30s%-10s%n",
                visitee.username(),
                visitee.name().firstName(),
                visitee.name().lastName(),
                visitee.email(),
                ListBackofficeUsersController.statusOf(visitee));
    }
}
