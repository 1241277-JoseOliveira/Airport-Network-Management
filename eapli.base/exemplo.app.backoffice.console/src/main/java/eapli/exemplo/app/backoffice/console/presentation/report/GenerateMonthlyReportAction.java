package eapli.exemplo.app.backoffice.console.presentation.report;

import eapli.framework.actions.Action;

public class GenerateMonthlyReportAction implements Action {

    @Override
    public boolean execute() {
        return new GenerateMonthlyReportUI().show();
    }
}
