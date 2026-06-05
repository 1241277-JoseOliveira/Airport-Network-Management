package eapli.exemplo.flightplanmanagement.domain;

import eapli.exemplo.airportmanagement.domain.Coordinates;
import eapli.exemplo.airportmanagement.domain.IataCode;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Testes unitários para o agregado FlightPlan e suas entidades/VOs.
 * Verifica invariantes de domínio (continuidade espacial e temporal dos legs).
 */
class FlightPlanTest {

    // --- Helpers ---

    private FlightSegment criarSegmentoValido() {
        return new FlightSegment(
                new Coordinates(41.2370, -8.6700),
                new Coordinates(38.7813, -9.1359),
                List.of(new AltitudeSlot(35000, 5000)),
                new WindCondition(270, 15.0));
    }

    private FlightLeg criarLeg(int num, String from, String to,
                               LocalDateTime dep, LocalDateTime arr) {
        return new FlightLeg(num,
                new DepartureInfo(new IataCode(from), dep),
                new ArrivalInfo(new IataCode(to), arr),
                new FuelLoad(5000.0),
                List.of(criarSegmentoValido()));
    }

    // --- Testes do FlightDesignator ---

    @Test
    void ensureFlightDesignatorAcceptsValidFormat() {
        FlightDesignator fd = new FlightDesignator("TP1234");
        assertEquals("TP1234", fd.toString());
    }

    @Test
    void ensureFlightDesignatorRejectsInvalidFormat() {
        assertThrows(IllegalArgumentException.class, () -> new FlightDesignator("12345"));
        assertThrows(IllegalArgumentException.class, () -> new FlightDesignator("ABCDE"));
        assertThrows(IllegalArgumentException.class, () -> new FlightDesignator(""));
    }

    // --- Testes do FuelLoad ---

    @Test
    void ensureFuelLoadRejectsZeroOrNegative() {
        assertThrows(IllegalArgumentException.class, () -> new FuelLoad(0));
        assertThrows(IllegalArgumentException.class, () -> new FuelLoad(-100));
    }

    @Test
    void ensureFuelLoadAcceptsPositiveValue() {
        FuelLoad fuel = new FuelLoad(5000.0);
        assertEquals(5000.0, fuel.amountKg(), 0.01);
    }

    // --- Testes do AltitudeSlot ---

    @Test
    void ensureAltitudeSlotRejectsZero() {
        assertThrows(IllegalArgumentException.class, () -> new AltitudeSlot(0, 5000));
    }

    @Test
    void ensureAltitudeSlotAcceptsPositive() {
        AltitudeSlot slot = new AltitudeSlot(35000, 5000);
        assertEquals(35000, slot.levelFeet());
    }

    // --- Testes do WindCondition ---

    @Test
    void ensureWindConditionRejectsInvalidDirection() {
        assertThrows(IllegalArgumentException.class, () -> new WindCondition(-1, 10.0));
        assertThrows(IllegalArgumentException.class, () -> new WindCondition(361, 10.0));
    }

    @Test
    void ensureWindConditionRejectsNegativeSpeed() {
        assertThrows(IllegalArgumentException.class, () -> new WindCondition(270, -5.0));
    }

    // --- Testes do FlightSegment ---

    @Test
    void ensureFlightSegmentRequiresAtLeastOneAltitudeSlot() {
        assertThrows(IllegalArgumentException.class, () ->
                new FlightSegment(
                        new Coordinates(41.0, -8.0),
                        new Coordinates(39.0, -9.0),
                        List.of(), // lista vazia
                        new WindCondition(270, 10.0)));
    }

    // --- Testes do FlightLeg ---

    @Test
    void ensureFlightLegRejectsArrivalBeforeDeparture() {
        LocalDateTime dep = LocalDateTime.of(2025, 12, 1, 10, 0);
        LocalDateTime arr = LocalDateTime.of(2025, 12, 1, 8, 0); // antes da partida!
        assertThrows(IllegalArgumentException.class, () ->
                criarLeg(1, "OPO", "LIS", dep, arr));
    }

    // --- Testes do FlightPlan (Invariantes do Agregado) ---

    @Test
    void ensureFlightPlanWithSingleLegIsValid() {
        FlightLeg leg = criarLeg(1, "OPO", "LIS",
                LocalDateTime.of(2025, 12, 1, 8, 30),
                LocalDateTime.of(2025, 12, 1, 9, 45));

        FlightPlan plan = new FlightPlan(
                new FlightDesignator("TAP1234"),
                FlightType.COMMERCIAL,
                new RouteDesignator("TP12"),
                null,
                null,
                List.of(leg)
        );
        assertNotNull(plan);
        assertEquals(FlightPlanStatus.DRAFT, plan.status());
        assertEquals(1, plan.legs().size());
    }

    @Test
    void ensureFlightPlanRejectsEmptyLegs() {
        assertThrows(IllegalArgumentException.class, () ->
                new FlightPlan(new FlightDesignator("TP1234"), FlightType.COMMERCIAL, new RouteDesignator("TP12"), null, null, List.of()));
    }

    @Test
    void ensureFlightPlanRejectsDiscontinuousAirports() {
        FlightLeg leg1 = criarLeg(1, "OPO", "LIS",
                LocalDateTime.of(2024, 12, 1, 10, 0),
                LocalDateTime.of(2024, 12, 1, 11, 0));
        
        FlightLeg leg2 = criarLeg(2, "FAO", "OPO",
                LocalDateTime.of(2024, 12, 1, 12, 0),
                LocalDateTime.of(2024, 12, 1, 13, 0));

        assertThrows(IllegalArgumentException.class, () -> {
            new FlightPlan(
                    new FlightDesignator("TAP1234"),
                    FlightType.COMMERCIAL,
                    new RouteDesignator("TP12"),
                    null,
                    null,
                    List.of(leg1, leg2)
            );
        });
    }

    @Test
    void ensureFlightPlanAcceptsContinuousMultiLeg() {
        // Leg 1: OPO -> LIS, Leg 2: LIS -> FAO (LIS == LIS ✓, tempos contínuos ✓)
        FlightLeg leg1 = criarLeg(1, "OPO", "LIS",
                LocalDateTime.of(2025, 12, 1, 8, 0),
                LocalDateTime.of(2025, 12, 1, 9, 0));
        FlightLeg leg2 = criarLeg(2, "LIS", "FAO",
                LocalDateTime.of(2025, 12, 1, 10, 0),
                LocalDateTime.of(2025, 12, 1, 11, 0));

        FlightPlan plan = new FlightPlan(new FlightDesignator("TP1234"), FlightType.COMMERCIAL, new RouteDesignator("TP12"), null, null, List.of(leg1, leg2));
        assertEquals(2, plan.legs().size());
    }

    @Test
    void ensureFlightPlanRejectsTemporallyInvalidLegs() {
        // Leg 1 chega às 10:00, Leg 2 parte às 09:00 — violação temporal!
        FlightLeg leg1 = criarLeg(1, "OPO", "LIS",
                LocalDateTime.of(2025, 12, 1, 8, 0),
                LocalDateTime.of(2025, 12, 1, 10, 0));
        FlightLeg leg2 = criarLeg(2, "LIS", "FAO",
                LocalDateTime.of(2025, 12, 1, 9, 0), // antes da chegada do leg 1!
                LocalDateTime.of(2025, 12, 1, 11, 0));

        assertThrows(IllegalArgumentException.class, () ->
                new FlightPlan(new FlightDesignator("TP1234"), FlightType.COMMERCIAL, new RouteDesignator("TP12"), null, null, List.of(leg1, leg2)));
    }

    // --- Testes dos novos Value Objects: PhaseSpeed, PhaseAltitude, FlightPhaseProfile ---

    @Test
    void ensurePhaseSpeedRejectsZeroOrNegative() {
        assertThrows(IllegalArgumentException.class, () -> new PhaseSpeed(0.0),
                "Velocidade 0 deve ser rejeitada");
        assertThrows(IllegalArgumentException.class, () -> new PhaseSpeed(-10.0),
                "Velocidade negativa deve ser rejeitada");
    }

    @Test
    void ensurePhaseAltitudeAcceptsZero() {
        // Altitude 0 é válida — representa o solo (descolagem/aterragem)
        PhaseAltitude alt = new PhaseAltitude(0.0);
        assertEquals(0.0, alt.altitudeMetres(), 0.001);
    }

    @Test
    void ensureFlightPhaseProfileRejectsInvalidPhaseType() {
        assertThrows(IllegalArgumentException.class,
                () -> new FlightPhaseProfile("TakeOff", new PhaseSpeed(200.0), new PhaseAltitude(3000.0)),
                "Tipo de fase inválido deve lançar excepção");
        assertThrows(IllegalArgumentException.class,
                () -> new FlightPhaseProfile("", new PhaseSpeed(200.0), null),
                "Tipo de fase vazio deve lançar excepção");
    }

    @Test
    void ensureFlightPhaseProfileAcceptsValidPhases() {
        FlightPhaseProfile climb   = new FlightPhaseProfile("Climb",   new PhaseSpeed(210.0), new PhaseAltitude(3000.0));
        FlightPhaseProfile cruise  = new FlightPhaseProfile("Cruise",  new PhaseSpeed(460.0), null);
        FlightPhaseProfile descend = new FlightPhaseProfile("Descend", new PhaseSpeed(140.0), new PhaseAltitude(3000.0));

        assertEquals("Climb",   climb.phaseType());
        assertEquals("Cruise",  cruise.phaseType());
        assertEquals("Descend", descend.phaseType());
        assertNull(cruise.altitude(), "PhaseAltitude deve ser null para Cruise sem altitude");
        assertEquals(210.0, climb.speedKnotsValue(), 0.001);
    }
}
