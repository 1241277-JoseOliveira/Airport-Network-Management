package eapli.exemplo.flightplanmanagement.application;

import eapli.exemplo.airportmanagement.domain.Coordinates;
import eapli.exemplo.airportmanagement.domain.IataCode;
import eapli.exemplo.flightplanmanagement.domain.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Testes unitários para {@link FlightPlanCsvExporter}.
 *
 * Verifica o formato do CSV gerado para o simulador C, com e sem FlightProfile.
 * Usa o padrão AAA (Arrange / Act / Assert).
 */
class FlightPlanCsvExporterTest {

    private FlightPlanCsvExporter exporter;

    // Coordenadas dos segmentos de teste (correspondentes ao CSV de referência)
    private static final Coordinates START_CLIMB  = new Coordinates(41.2370, -8.6700);
    private static final Coordinates END_CLIMB    = new Coordinates(40.9000, -8.5000);
    private static final Coordinates END_CRUISE   = new Coordinates(40.4000, -8.3000);
    private static final Coordinates END_DESCEND  = new Coordinates(40.2000, -8.2000);

    @BeforeEach
    void setUp() {
        exporter = new FlightPlanCsvExporter();
    }

    // ========================================================================
    // Helpers
    // ========================================================================

    private FlightSegment segmento(Coordinates start, Coordinates end) {
        return new FlightSegment(start, end,
                List.of(new AltitudeSlot(35000, 5000)),
                new WindCondition(270, 15.0));
    }

    private FlightLeg legComPerfil(FlightProfile profile) {
        List<FlightSegment> segs = List.of(
                segmento(START_CLIMB, END_CLIMB),
                segmento(END_CLIMB, END_CRUISE),
                segmento(END_CRUISE, END_DESCEND));

        FlightLeg leg = new FlightLeg(1,
                new DepartureInfo(new IataCode("OPO"), LocalDateTime.of(2025, 12, 1, 8, 30)),
                new ArrivalInfo(new IataCode("LIS"),   LocalDateTime.of(2025, 12, 1, 9, 45)),
                new FuelLoad(80000.0),
                segs);
        if (profile != null) {
            leg.withFlightProfile(profile);
        }
        return leg;
    }

    private FlightPlan criarPlano(FlightLeg leg) {
        return new FlightPlan(
                new FlightDesignator("TP1234"),
                FlightType.COMMERCIAL,
                new RouteDesignator("TP12"),
                null, null,
                null, null,
                List.of(leg));
    }

    private FlightProfile perfilCompleto() {
        return new FlightProfile(
                new FlightPhaseProfile("Climb",   new PhaseSpeed(210.0), new PhaseAltitude(3000.0)),
                new FlightPhaseProfile("Cruise",  new PhaseSpeed(460.0), null),
                new FlightPhaseProfile("Descend", new PhaseSpeed(140.0), new PhaseAltitude(3000.0)));
    }

    // ========================================================================
    // Testes
    // ========================================================================

    @Test
    void ensureExportProducesCorrectHeader() {
        // Arrange
        FlightPlan plan = criarPlano(legComPerfil(null));

        // Act
        String csv = exporter.export(plan);
        String firstLine = csv.lines().findFirst().orElse("");

        // Assert
        assertEquals(
                "FlightID,Type,LatInit,LonInit,AltInit,Speed,LatTarget,LonTarget,AltTarget," +
                "Fuel,WingArea,AspectRatio,OswaldE,EmptyWeight,Payload,NumEngines,TSFC,ThrustV0,ThrustVMax,WindDirectionDeg,WindSpeedKnots",
                firstLine,
                "A primeira linha do CSV deve ser o cabeçalho exacto");
    }

    @Test
    void ensureExportProducesThreeLinesPerLeg() {
        // Arrange — 1 leg com FlightProfile → deve gerar exactamente 3 linhas de dados + 1 cabeçalho
        FlightPlan plan = criarPlano(legComPerfil(perfilCompleto()));

        // Act
        String csv = exporter.export(plan);
        long dataLines = csv.lines()
                .skip(1) // skip header
                .filter(l -> !l.isBlank())
                .count();

        // Assert
        assertEquals(3, dataLines,
                "Um plano com 1 leg deve produzir exactamente 3 linhas de dados (Climb, Cruise, Descend)");
    }

    @Test
    void ensureExportUsesFlightProfileSpeedWhenAvailable() {
        // Arrange — FlightProfile define Climb @ 210 kt
        FlightPlan plan = criarPlano(legComPerfil(perfilCompleto()));

        // Act
        String csv = exporter.export(plan);
        String climbLine = csv.lines()
                .skip(1)
                .filter(l -> l.contains(",Climb,"))
                .findFirst()
                .orElse("");

        // Assert
        assertFalse(climbLine.isEmpty(), "Deve existir uma linha Climb");
        // Formato: FlightID,Climb,LatInit,LonInit,AltInit,Speed,...
        // Campo Speed é o 6.º (índice 5)
        String[] fields = climbLine.split(",");
        double speed = Double.parseDouble(fields[5]);
        assertEquals(210.0, speed, 0.01,
                "O Speed da linha Climb deve vir do FlightProfile (210.0 kt)");
    }

    @Test
    void ensureExportFallsBackToSegmentSpeedWithoutProfile() {
        // Arrange — sem FlightProfile: fallback para velocidade do vento do segmento (15.0 kt)
        FlightPlan plan = criarPlano(legComPerfil(null));

        // Act
        String csv = exporter.export(plan);
        String climbLine = csv.lines()
                .skip(1)
                .filter(l -> l.contains(",Climb,"))
                .findFirst()
                .orElse("");

        // Assert
        assertFalse(climbLine.isEmpty(), "Deve existir uma linha Climb mesmo sem FlightProfile");
        String[] fields = climbLine.split(",");
        double speed = Double.parseDouble(fields[5]);
        // Sem FlightProfile, a velocidade proxy é a do WindCondition (15.0 kt)
        assertEquals(15.0, speed, 0.01,
                "Sem FlightProfile, o Speed deve ser inferido da WindCondition do segmento (15.0 kt)");
    }

    @Test
    void ensureExportIncludesWindData() {
        // Arrange
        FlightPlan plan = criarPlano(legComPerfil(null));

        // Act
        String csv = exporter.export(plan);
        String climbLine = csv.lines()
                .skip(1)
                .filter(l -> l.contains(",Climb,"))
                .findFirst()
                .orElse("");

        // Assert
        assertFalse(climbLine.isEmpty(), "Deve existir uma linha Climb");
        String[] fields = climbLine.split(",");
        // O array deve ter 21 elementos. Os últimos são os ventos: WindDirectionDeg(19), WindSpeedKnots(20)
        assertTrue(fields.length >= 21, "A linha deve ter os campos do vento");
        assertEquals(270, Integer.parseInt(fields[19]), "A direção do vento deve ser exportada");
        assertEquals(15.0, Double.parseDouble(fields[20]), 0.01, "A velocidade do vento deve ser exportada");
    }
}
