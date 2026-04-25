package eapli.exemplo.app.backoffice.console.presentation.airport;

import eapli.framework.actions.Action;

public class AddAirportAction implements Action {
    @Override
    public boolean execute() {
        return new AddAirportUI().show();
    }
}