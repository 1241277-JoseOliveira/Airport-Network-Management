package eapli.exemplo.app.backoffice.console.presentation.aircraft;

import eapli.exemplo.aircraftmanagement.application.RetireAircraftController;
import eapli.exemplo.aircraftmanagement.domain.Aircraft;
import eapli.framework.presentation.console.AbstractUI;
import eapli.framework.presentation.console.SelectWidget;

@SuppressWarnings("squid:S106")
public class RetireAircraftUI extends AbstractUI {

    private final RetireAircraftController controller = new RetireAircraftController();

    @Override
    protected boolean doShow() {
        final Iterable<Aircraft> fleet = controller.activeFleet();
        if (!fleet.iterator().hasNext()) {
            System.out.println("No active aircraft in the fleet.");
            return true;
        }

        final SelectWidget<Aircraft> selector = new SelectWidget<>(
                "Select aircraft to retire from fleet:", fleet, new AircraftPrinter());
        selector.show();
        final Aircraft selected = selector.selectedElement();

        if (selected == null) {
            System.out.println("No aircraft selected.");
            return true;
        }

        try {
            controller.retireAircraft(selected.registration());
            System.out.println("\n>>> Aircraft retired successfully: " + selected.registration() + " <<<");
        } catch (final Exception e) {
            System.out.println("\n[ERROR] " + e.getMessage());
        }

        return true;
    }

    @Override
    public String headline() {
        return "Retire Aircraft from Fleet";
    }
}
