package eapli.exemplo.app.backoffice.console.presentation.aircontrolarea;

import eapli.exemplo.aircontrolarea.domain.AirControlArea;
import eapli.framework.visitor.Visitor;

public class AirControlAreaPrinter implements Visitor<AirControlArea> {

    @Override
    public void visit(final AirControlArea visitee) {
        System.out.printf("%s - Reservas: %s", visitee.areaCode(), visitee.minimumFuelReserve());
    }
}
