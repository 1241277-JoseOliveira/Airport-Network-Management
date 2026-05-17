package eapli.exemplo.aircontrolarea.domain;

import eapli.exemplo.airportmanagement.domain.Coordinates;
import static org.junit.Assert.*;
import org.junit.Test;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Testes unitários para o Aggregate Root {@link AirControlArea}
 * e os seus Value Objects ({@link AreaCode}, {@link FuelCapacity}).
 */
public class AirControlAreaTest {

    // --- Dados de teste reutilizáveis ---
    private static final AreaCode VALID_CODE = new AreaCode("EUR01");
    private static final FuelCapacity VALID_FUEL = new FuelCapacity(5000.0);
    private static final List<Coordinates> VALID_BOUNDARY = Arrays.asList(
            new Coordinates(41.0, -8.0),
            new Coordinates(42.0, -7.0),
            new Coordinates(40.0, -9.0)
    );

    // =====================================================
    // AirControlArea — Construção com sucesso
    // =====================================================

    @Test
    public void ensureValidAirControlAreaIsCreated() {
        final AirControlArea area = new AirControlArea(VALID_CODE, VALID_BOUNDARY, VALID_FUEL);
        assertNotNull(area);
        assertEquals(VALID_CODE, area.areaCode());
        assertEquals(3, area.boundaryVertices().size());
        assertEquals(VALID_FUEL, area.minimumFuelReserve());
    }

    @Test
    public void ensureContainsCoordinatesInsideBoundary() {
        final List<Coordinates> rectangle = Arrays.asList(
                new Coordinates(40.0, -9.0),
                new Coordinates(42.0, -9.0),
                new Coordinates(42.0, -7.0),
                new Coordinates(40.0, -7.0));
        final AirControlArea area = new AirControlArea(VALID_CODE, rectangle, VALID_FUEL);
        assertTrue(area.containsCoordinates(new Coordinates(41.0, -8.0)));
    }

    @Test
    public void ensureRejectsCoordinatesOutsideBoundary() {
        final List<Coordinates> rectangle = Arrays.asList(
                new Coordinates(40.0, -9.0),
                new Coordinates(42.0, -9.0),
                new Coordinates(42.0, -7.0),
                new Coordinates(40.0, -7.0));
        final AirControlArea area = new AirControlArea(VALID_CODE, rectangle, VALID_FUEL);
        assertFalse(area.containsCoordinates(new Coordinates(0.0, 0.0)));
    }

    @Test
    public void ensureBoundaryVerticesAreDefensiveCopy() {
        final AirControlArea area = new AirControlArea(VALID_CODE, VALID_BOUNDARY, VALID_FUEL);
        // A lista devolvida deve ser não-modificável (imutável)
        try {
            area.boundaryVertices().add(new Coordinates(0, 0));
            fail("Deveria lançar UnsupportedOperationException");
        } catch (UnsupportedOperationException e) {
            // esperado
        }
    }

    // =====================================================
    // AirControlArea — Casos de erro
    // =====================================================

    @Test(expected = IllegalArgumentException.class)
    public void ensureCodeCannotBeNull() {
        new AirControlArea(null, VALID_BOUNDARY, VALID_FUEL);
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureBoundaryCannotBeNull() {
        new AirControlArea(VALID_CODE, null, VALID_FUEL);
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureBoundaryMustHaveAtLeast3Vertices() {
        final List<Coordinates> twoVertices = Arrays.asList(
                new Coordinates(41.0, -8.0),
                new Coordinates(42.0, -7.0)
        );
        new AirControlArea(VALID_CODE, twoVertices, VALID_FUEL);
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureBoundaryCannotBeEmpty() {
        new AirControlArea(VALID_CODE, Collections.emptyList(), VALID_FUEL);
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureFuelCannotBeNull() {
        new AirControlArea(VALID_CODE, VALID_BOUNDARY, null);
    }

    // =====================================================
    // AreaCode — Construção com sucesso
    // =====================================================

    @Test
    public void ensureValidAreaCodeIsCreated() {
        final AreaCode code = new AreaCode("NAM03");
        assertEquals("NAM03", code.toString());
    }

    @Test
    public void ensureAreaCodeEquality() {
        final AreaCode code1 = new AreaCode("EUR01");
        final AreaCode code2 = new AreaCode("EUR01");
        assertEquals(code1, code2);
        assertEquals(code1.hashCode(), code2.hashCode());
    }

    // =====================================================
    // AreaCode — Casos de erro
    // =====================================================

    @Test(expected = IllegalArgumentException.class)
    public void ensureAreaCodeCannotBeNull() {
        new AreaCode(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureAreaCodeCannotBeEmpty() {
        new AreaCode("");
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureAreaCodeRejectsInvalidFormat() {
        new AreaCode("eu01"); // letras minúsculas
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureAreaCodeRejectsTooShort() {
        new AreaCode("EU1");
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureAreaCodeRejectsNoDigits() {
        new AreaCode("EURAA");
    }

    // =====================================================
    // FuelCapacity — Construção com sucesso
    // =====================================================

    @Test
    public void ensureValidFuelCapacityIsCreated() {
        final FuelCapacity fuel = new FuelCapacity(1000.0);
        assertEquals(1000.0, fuel.valueLitres(), 0.001);
    }

    @Test
    public void ensureFuelCapacityEquality() {
        final FuelCapacity f1 = new FuelCapacity(5000.0);
        final FuelCapacity f2 = new FuelCapacity(5000.0);
        assertEquals(f1, f2);
    }

    // =====================================================
    // FuelCapacity — Casos de erro
    // =====================================================

    @Test(expected = IllegalArgumentException.class)
    public void ensureFuelCapacityCannotBeZero() {
        new FuelCapacity(0.0);
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureFuelCapacityCannotBeNegative() {
        new FuelCapacity(-100.0);
    }
}
