package eapli.exemplo.app.backoffice.console.presentation.aircraft;

import eapli.exemplo.aircraftmanagement.domain.Aircraft;
import eapli.exemplo.flightmanagement.application.CreateFlightController;
import eapli.exemplo.flightmanagement.domain.Flight;
import eapli.exemplo.flightplanmanagement.domain.FlightRoute;
import eapli.exemplo.infrastructure.persistence.PersistenceContext;
import eapli.framework.io.util.Console;
import eapli.framework.presentation.console.AbstractUI;
import eapli.framework.presentation.console.SelectWidget;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;

@SuppressWarnings("squid:S106")
public class CreateFlightUI extends AbstractUI {

    private final CreateFlightController controller = new CreateFlightController();

    @Override
    protected boolean doShow() {
        final Iterable<Aircraft> aircraft = controller.assignableAircraft();
        Iterable<FlightRoute> routes = PersistenceContext.repositories().flightRoutes().findAll();

        if (!aircraft.iterator().hasNext()) {
            System.out.println("No assignable aircraft in the fleet.");
            return true;
        }

        if (!routes.iterator().hasNext()) {
            System.out.println("No available flight route.");
            return true;
        }

        final SelectWidget<Aircraft> selector = new SelectWidget<>(
                "Select aircraft for the new flight:", aircraft, new AircraftPrinter());
        selector.show();
        final Aircraft selected = selector.selectedElement();

        if (selected == null) {
            System.out.println("No aircraft selected.");
            return true;
        }

        try {
            final LocalDateTime departure = readDateTime("Scheduled departure (AAAA-MM-DDTHH:MM): ");
            final String designation = Console.readLine("Flight Route Designation: ");

            FlightRoute route = null;
            for(FlightRoute r : routes)
                if(r.getDesignator().route().equals(designation))
                    route = r;

            final Flight flight = controller.createFlight(selected.registration(), route, departure);
            System.out.println("\n>>> Flight created successfully (id=" + flight.identity()
                    + ", status=" + flight.status() + ") <<<");
        } catch (final Exception e) {
            System.out.println("\n[ERROR] " + e.getMessage());
        }

        return true;
    }

    private static LocalDateTime readDateTime(final String prompt) {
        while (true) {
            final String text = Console.readLine(prompt);
            try {
                return LocalDateTime.parse(text.trim());
            } catch (final DateTimeParseException e) {
                System.out.println("Invalid date/time. Use format AAAA-MM-DDTHH:MM (e.g. 2026-05-20T14:30).");
            }
        }
    }

    @Override
    public String headline() {
        return "Create Flight";
    }
}
