package eapli.exemplo.app.backoffice.console.presentation.weather;

import eapli.framework.actions.Action;

/**
 * Menu action that launches the {@link ImportBulkWeatherDataUI}.
 */
public class ImportBulkWeatherDataAction implements Action {

    @Override
    public boolean execute() {
        return new ImportBulkWeatherDataUI().show();
    }
}
