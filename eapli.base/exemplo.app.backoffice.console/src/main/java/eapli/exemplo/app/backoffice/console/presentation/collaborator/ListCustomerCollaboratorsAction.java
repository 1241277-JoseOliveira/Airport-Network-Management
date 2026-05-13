package eapli.exemplo.app.backoffice.console.presentation.collaborator;

import eapli.framework.actions.Action;

public class ListCustomerCollaboratorsAction implements Action {

    @Override
    public boolean execute() {
        return new ListCustomerCollaboratorsUI().show();
    }
}
