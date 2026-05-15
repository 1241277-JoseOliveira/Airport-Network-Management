package eapli.exemplo.app.backoffice.console.presentation.authz;

import eapli.framework.actions.Action;

public class ListBackofficeUsersAction implements Action {

    @Override
    public boolean execute() {
        return new ListBackofficeUsersUI().show();
    }
}
