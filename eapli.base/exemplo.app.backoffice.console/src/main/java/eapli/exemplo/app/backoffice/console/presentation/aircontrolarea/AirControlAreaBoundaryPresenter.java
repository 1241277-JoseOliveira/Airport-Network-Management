package eapli.exemplo.app.backoffice.console.presentation.aircontrolarea;

import eapli.exemplo.aircontrolarea.domain.AirControlArea;
import eapli.exemplo.airportmanagement.domain.Coordinates;

/**
 * Apresenta a fronteira geográfica de uma ACA na consola (US052 — orientar o operador).
 */
public final class AirControlAreaBoundaryPresenter {

    private AirControlAreaBoundaryPresenter() {
    }

    public static void showBoundary(final AirControlArea area) {
        System.out.println("\n--- Fronteira da área " + area.areaCode() + " ---");
        int index = 1;
        for (final Coordinates vertex : area.boundaryVertices()) {
            System.out.printf("  Vértice %d: latitude %.4f, longitude %.4f%n",
                    index++, vertex.latitude(), vertex.longitude());
        }
        showBoundingBoxHint(area);
        System.out.println("As coordenadas do aeroporto devem estar dentro deste polígono.\n");
    }

    private static void showBoundingBoxHint(final AirControlArea area) {
        double minLat = Double.POSITIVE_INFINITY;
        double maxLat = Double.NEGATIVE_INFINITY;
        double minLon = Double.POSITIVE_INFINITY;
        double maxLon = Double.NEGATIVE_INFINITY;

        for (final Coordinates vertex : area.boundaryVertices()) {
            minLat = Math.min(minLat, vertex.latitude());
            maxLat = Math.max(maxLat, vertex.latitude());
            minLon = Math.min(minLon, vertex.longitude());
            maxLon = Math.max(maxLon, vertex.longitude());
        }

        System.out.printf("  Intervalo aproximado: latitude [%.4f , %.4f], longitude [%.4f , %.4f]%n",
                minLat, maxLat, minLon, maxLon);
    }

    public static void showCoordinatesCheck(final Coordinates coordinates, final boolean inside) {
        if (inside) {
            System.out.printf("✓ Coordenadas (%.4f, %.4f) estão dentro da área selecionada.%n",
                    coordinates.latitude(), coordinates.longitude());
        } else {
            System.out.printf("✗ Coordenadas (%.4f, %.4f) estão FORA da área selecionada.%n",
                    coordinates.latitude(), coordinates.longitude());
        }
    }
}
