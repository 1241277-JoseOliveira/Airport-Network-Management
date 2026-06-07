package eapli.exemplo.app.backoffice.console.presentation.flightplan;

import eapli.exemplo.flightplanmanagement.application.DeleteFlightRouteController;
import eapli.framework.io.util.Console;
import eapli.framework.presentation.console.AbstractUI;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class DeleteFlightRouteUI extends AbstractUI {

    private final DeleteFlightRouteController controller = new DeleteFlightRouteController();

    @Override
    protected boolean doShow() {
        try {
            String date = Console.readLine("Insert the date to remove all routes onwards: ");
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
            LocalDateTime dateTime = LocalDateTime.parse(date, formatter);
            int deleted = controller.deleteFlightRoute(dateTime);

            if(deleted == 0)
                System.out.println("No flight route has been deleted.");
            else
                System.out.println("Successfully deleted " + deleted + " flight routes!");
        } catch (final IllegalArgumentException e) {
            System.out.println("\n ERRO: " + e.getMessage());
        }

        return false;
    }

    @Override
    public String headline() {
        return "Delete Flight Route";
    }
}
