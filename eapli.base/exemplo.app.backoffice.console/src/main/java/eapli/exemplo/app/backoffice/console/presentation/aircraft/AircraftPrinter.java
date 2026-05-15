package eapli.exemplo.app.backoffice.console.presentation.aircraft;

import eapli.exemplo.aircraftmanagement.domain.Aircraft;
import eapli.framework.visitor.Visitor;

@SuppressWarnings("squid:S106")
public class AircraftPrinter implements Visitor<Aircraft> {

    @Override
    public void visit(final Aircraft aircraft) {
        System.out.printf("%-12s | status: %s%n", aircraft.registration(), aircraft.status());
    }
}
