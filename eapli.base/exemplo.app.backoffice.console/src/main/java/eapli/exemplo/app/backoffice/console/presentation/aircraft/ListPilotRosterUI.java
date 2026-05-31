package eapli.exemplo.app.backoffice.console.presentation.aircraft;

import eapli.exemplo.pilotmanagement.application.ListPilotRosterController;
import eapli.exemplo.pilotmanagement.dto.PilotDTO;
import eapli.framework.presentation.console.AbstractUI;

/**
 * UI for US076 - List Pilot Roster
 */
public class ListPilotRosterUI extends AbstractUI {

    private final ListPilotRosterController controller = new ListPilotRosterController();

    @Override
    protected boolean doShow() {
        try {
            final Iterable<PilotDTO> pilots = controller.listPilotRoster();

            System.out.println("=================================================");
            System.out.println("                 PILOT ROSTER                    ");
            System.out.println("=================================================");

            if (!pilots.iterator().hasNext()) {
                System.out.println("No pilots found for your company.");
            } else {
                for (final PilotDTO pilot : pilots) {
                    System.out.printf("Username: %-15s | Certifications: %d | Active: %s\n",
                            pilot.systemUsername, pilot.certifiedModelsCount, pilot.active ? "Yes" : "No");
                }
            }
            System.out.println("=================================================");

        } catch (final IllegalStateException | IllegalArgumentException e) {
            System.out.println("\n[ERROR] " + e.getMessage());
        } catch (final Exception e) {
            System.out.println("\n[ERROR] An unexpected error occurred: " + e.getMessage());
        }

        return true;
    }

    @Override
    public String headline() {
        return "List Pilot Roster";
    }
}
