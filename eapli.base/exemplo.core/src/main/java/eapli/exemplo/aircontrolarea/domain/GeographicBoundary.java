package eapli.exemplo.aircontrolarea.domain;

import eapli.exemplo.airportmanagement.domain.Coordinates;
import eapli.framework.domain.model.ValueObject;
import eapli.framework.validations.Preconditions;

import java.util.Collections;
import java.util.List;

/**
 * Value Object que representa o polígono geográfico de fronteira de uma Air Control Area.
 * US052 AC6 — valida se coordenadas pertencem à área.
 */
public class GeographicBoundary implements ValueObject {

    private final List<Coordinates> vertices;

    public GeographicBoundary(final List<Coordinates> vertices) {
        Preconditions.nonNull(vertices, "Os vértices da fronteira são obrigatórios.");
        Preconditions.ensure(vertices.size() >= 3,
                "A fronteira geográfica deve ter pelo menos 3 vértices.");
        this.vertices = List.copyOf(vertices);
    }

    public List<Coordinates> vertices() {
        return Collections.unmodifiableList(vertices);
    }

    /**
     * Verifica se um ponto (coordenadas do aeroporto) está dentro do polígono da fronteira.
     * Utiliza o algoritmo ray-casting (ponto-no-polígono).
     */
    public boolean contains(final Coordinates point) {
        Preconditions.nonNull(point, "As coordenadas são obrigatórias.");

        final int vertexCount = vertices.size();
        boolean inside = false;

        for (int i = 0, j = vertexCount - 1; i < vertexCount; j = i++) {
            final double yi = vertices.get(i).latitude();
            final double xi = vertices.get(i).longitude();
            final double yj = vertices.get(j).latitude();
            final double xj = vertices.get(j).longitude();

            if (Math.abs(yj - yi) < 1e-12) {
                continue;
            }

            final boolean intersects = ((yi > point.latitude()) != (yj > point.latitude()))
                    && (point.longitude()
                    < (xj - xi) * (point.latitude() - yi) / (yj - yi) + xi);

            if (intersects) {
                inside = !inside;
            }
        }

        return inside;
    }
}
