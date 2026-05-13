package eapli.exemplo.app.backoffice.console.presentation.aircontrolarea;

import eapli.exemplo.aircontrolarea.application.RegisterAirControlAreaController;
import eapli.exemplo.aircontrolarea.domain.AirControlArea;
import eapli.exemplo.airportmanagement.domain.Coordinates;
import eapli.framework.io.util.Console;
import eapli.framework.presentation.console.AbstractUI;

import java.util.ArrayList;
import java.util.List;

/**
 * UI de consola para o caso de uso US050 — Registar uma Air Control Area.
 * Estende {@link AbstractUI} e usa exclusivamente os utilitários {@link Console}
 * da framework EAPLI (sem java.util.Scanner).
 */
public class RegisterAirControlAreaUI extends AbstractUI {

    private final RegisterAirControlAreaController controller = new RegisterAirControlAreaController();

    @Override
    protected boolean doShow() {
        try {
            final String code = Console.readLine("Código da Área (ex: EUR01): ");

            int numCoords;
            do {
                numCoords = Console.readInteger("Número de vértices da fronteira (mínimo 3): ");
                if (numCoords < 3) {
                    System.out.println("Uma fronteira válida tem de ter pelo menos 3 vértices!");
                }
            } while (numCoords < 3);

            final List<Coordinates> vertices = new ArrayList<>();
            for (int i = 0; i < numCoords; i++) {
                System.out.println("--- Vértice " + (i + 1) + " ---");
                final double lat = Console.readDouble("  Latitude: ");
                final double lon = Console.readDouble("  Longitude: ");
                vertices.add(new Coordinates(lat, lon));
            }

            final double fuelLitres = Console.readDouble("Reserva mínima de combustível (litros): ");

            final AirControlArea area = controller.registerAirControlArea(code, vertices, fuelLitres);

            System.out.println("\n✅ Air Control Area registada com sucesso!");
            System.out.println("   Código: " + area.areaCode());
            System.out.println("   Vértices: " + area.boundaryVertices().size());
            System.out.println("   Combustível mínimo: " + area.minimumFuelReserve());

        } catch (final IllegalArgumentException e) {
            System.out.println("\n❌ ERRO: " + e.getMessage());
        }

        return false;
    }

    @Override
    public String headline() {
        return "Registar Air Control Area (US050)";
    }
}
