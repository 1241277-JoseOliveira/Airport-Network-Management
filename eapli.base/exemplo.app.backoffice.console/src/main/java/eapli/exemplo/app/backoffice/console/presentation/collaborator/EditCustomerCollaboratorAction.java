package eapli.exemplo.app.backoffice.console.presentation.collaborator;

import eapli.framework.actions.Action;

public class EditCustomerCollaboratorAction implements Action {

    @Override
    public boolean execute() {
        return new EditCustomerCollaboratorUI().show();
    }
}
