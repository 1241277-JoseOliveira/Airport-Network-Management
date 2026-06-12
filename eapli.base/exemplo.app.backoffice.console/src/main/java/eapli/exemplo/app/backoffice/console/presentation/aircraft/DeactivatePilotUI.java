package eapli.exemplo.app.backoffice.console.presentation.aircraft;

import eapli.exemplo.pilotmanagement.application.DeactivatePilotController;
import eapli.exemplo.pilotmanagement.dto.PilotDTO;
import eapli.framework.io.util.Console;
import eapli.framework.presentation.console.AbstractUI;

import java.util.List;

/**
 * Console UI for US077 — Deactivate a Pilot.
 *
 * @author US077
 */
public class DeactivatePilotUI extends AbstractUI {

    private final DeactivatePilotController controller = new DeactivatePilotController();

    @Override
    protected boolean doShow() {
        System.out.println("=== Deactivate Pilot ===");

        final List<PilotDTO> activePilots = controller.activePilotsOfMyCompany();

        if (activePilots.isEmpty()) {
            System.out.println("No active pilots found in your company.");
            return false;
        }

        System.out.println("\nActive Pilots:");
        for (int i = 0; i < activePilots.size(); i++) {
            System.out.println((i + 1) + ". " + activePilots.get(i));
        }

        final int selected = Console.readInteger("\nSelect a pilot to deactivate (or 0 to cancel): ");
        if (selected == 0) {
            System.out.println("Operation cancelled.");
            return false;
        }
        if (selected < 1 || selected > activePilots.size()) {
            System.out.println("Invalid option.");
            return false;
        }

        final PilotDTO chosen = activePilots.get(selected - 1);

        final String confirm = Console.readLine(
                "Are you sure you want to deactivate pilot '" + chosen.systemUsername + "'? (yes/no): ");
        if (!"yes".equalsIgnoreCase(confirm.trim())) {
            System.out.println("Operation cancelled.");
            return false;
        }

        try {
            final PilotDTO updated = controller.deactivatePilot(chosen.systemUsername);
            System.out.println("\n>>> Pilot '" + updated.systemUsername + "' successfully deactivated. <<<");
        } catch (IllegalStateException e) {
            System.out.println("\nERROR: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("\nUnexpected error: " + e.getMessage());
        }

        return false;
    }

    @Override
    public String headline() {
        return "Deactivate Pilot (US077)";
    }
}
