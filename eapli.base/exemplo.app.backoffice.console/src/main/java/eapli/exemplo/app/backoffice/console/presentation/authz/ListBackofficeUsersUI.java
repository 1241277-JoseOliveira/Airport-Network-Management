package eapli.exemplo.app.backoffice.console.presentation.authz;

import eapli.exemplo.usermanagement.application.ListBackofficeUsersController;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;
import eapli.framework.presentation.console.AbstractListUI;
import eapli.framework.visitor.Visitor;

@SuppressWarnings("squid:S106")
public class ListBackofficeUsersUI extends AbstractListUI<SystemUser> {

    private final ListBackofficeUsersController controller = new ListBackofficeUsersController();

    @Override
    public String headline() {
        return "List Backoffice Users";
    }

    @Override
    protected String emptyMessage() {
        return "No backoffice users found.";
    }

    @Override
    protected Iterable<SystemUser> elements() {
        return controller.backofficeUsers();
    }

    @Override
    protected Visitor<SystemUser> elementPrinter() {
        return new BackofficeUserPrinter();
    }

    @Override
    protected String elementName() {
        return "Backoffice User";
    }

    @Override
    protected String listHeader() {
        return String.format("#  %-12s%-20s%-20s%-30s%-10s", "USERNAME", "F. NAME", "L. NAME", "EMAIL", "STATUS");
    }
}
