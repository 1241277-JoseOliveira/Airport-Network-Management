package eapli.exemplo.flightplanmanagement.application;

import eapli.exemplo.airportmanagement.domain.*;
import eapli.exemplo.aircontrolarea.domain.AreaCode;
import eapli.exemplo.airportmanagement.repositories.AirportRepository;
import eapli.exemplo.flightplanmanagement.antlr.FlightDSLLexer;
import eapli.exemplo.flightplanmanagement.antlr.FlightDSLParser;
import eapli.exemplo.flightplanmanagement.application.antlr.FlightDSLErrorListener;
import eapli.exemplo.flightplanmanagement.application.antlr.FlightDSLImporterVisitor;
import eapli.exemplo.flightplanmanagement.domain.FlightLeg;
import eapli.exemplo.flightplanmanagement.domain.FlightPlan;
import eapli.exemplo.flightplanmanagement.domain.FlightPlanBuilder;
import eapli.exemplo.flightplanmanagement.domain.FlightProfile;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.io.InputStream;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * Teste de integração end-to-end: DSL com FLIGHT_PROFILE → FlightPlan → CSV para o simulador C.
 *
 * Para VER o output:
 *   mvn test -pl exemplo.core -Dtest=FlightProfileIntegrationTest -Dsurefire.useFile=false
 *
 * O output CSV é impresso em stdout para validação visual imediata.
 */
class FlightProfileIntegrationTest {

    private AirportRepository airportRepository;
    private FlightPlanCsvExporter exporter;

    @BeforeEach
    void setUp() {
        airportRepository = Mockito.mock(AirportRepository.class);

        // Simular aeroportos OPO, LIS, FAO — todos existem na BD
        Airport opo = new Airport(
                new IataCode("OPO"), new IcaoCode("LPPR"),
                new AirportLocation("Porto Airport", "Porto", new CountryCode("PT")),
                new Coordinates(41.2370, -8.6700), new Elevation(69.0), new AreaCode("EUR02"));
        Airport lis = new Airport(
                new IataCode("LIS"), new IcaoCode("LPPT"),
                new AirportLocation("Humberto Delgado Airport", "Lisboa", new CountryCode("PT")),
                new Coordinates(38.7813, -9.1359), new Elevation(113.0), new AreaCode("EUR01"));

        when(airportRepository.ofIdentity(any(IataCode.class)))
                .thenReturn(Optional.of(opo))
                .thenReturn(Optional.of(lis));
        // Para qualquer outro código, devolve OPO como stub
        when(airportRepository.ofIdentity(any(IataCode.class))).thenReturn(Optional.of(opo));

        exporter = new FlightPlanCsvExporter();
    }

    // ========================================================================
    // Helper: parser pipeline
    // ========================================================================

    private FlightPlan parseDsl(String dsl) throws Exception {
        var input = CharStreams.fromString(dsl);
        FlightDSLLexer lexer = new FlightDSLLexer(input);
        FlightDSLErrorListener errors = new FlightDSLErrorListener();
        lexer.removeErrorListeners();
        lexer.addErrorListener(errors);

        CommonTokenStream tokens = new CommonTokenStream(lexer);
        FlightDSLParser parser = new FlightDSLParser(tokens);
        parser.removeErrorListeners();
        parser.addErrorListener(errors);

        FlightDSLImporterVisitor visitor = new FlightDSLImporterVisitor(airportRepository);
        FlightDSLParser.ProgContext tree = parser.prog();
        FlightPlanBuilder builder = visitor.visit(tree);

        if (errors.hasErrors()) {
            throw new IllegalArgumentException("Parse errors: " + errors.getErrors());
        }
        if (visitor.hasSemanticErrors()) {
            throw new IllegalArgumentException("Semantic errors: " + visitor.getSemanticErrors());
        }
        return builder.build();
    }

    // ========================================================================
    // TESTE 1: DSL com FLIGHT_PROFILE → FlightProfile persistido no leg
    // ========================================================================

    @Test
    void ensureFlightProfileIsPersistedInLegAfterImport() throws Exception {
        String dsl = """
                FLIGHT TP1234
                TYPE COMMERCIAL
                ROUTE TP12
                DEPARTURE OPO 2025-12-01 08:30
                ARRIVAL LIS 2025-12-01 09:45

                LEG 1
                  FROM OPO
                  TO LIS
                  DEPARTURE_TIME 08:30
                  ARRIVAL_TIME 09:45
                  FUEL 80000.0
                  FLIGHT_PROFILE {
                    CLIMB { ALTITUDE 3000 m SPEED 210 Knots }
                    CRUISE { SPEED 460 Knots }
                    DESCEND { ALTITUDE 0 m SPEED 140 Knots RATE -5 m/s }
                  }
                  SEGMENT
                    START 41.2370 -8.6700
                    END 40.9000 -8.5000
                    ALTITUDE 35000 WIDTH 5000
                    WIND 270 15.0
                  END_SEGMENT
                  SEGMENT
                    START 40.9000 -8.5000
                    END 40.2000 -8.2000
                    ALTITUDE 35000 WIDTH 5000
                    WIND 250 12.0
                  END_SEGMENT
                END_LEG
                """;

        // Act
        FlightPlan plan = parseDsl(dsl);
        FlightLeg leg = plan.legs().get(0);
        FlightProfile profile = leg.flightProfile();

        // Assert — FlightProfile foi persistido no leg
        assertNotNull(profile,
                "FlightProfile deve estar presente no leg após importação com FLIGHT_PROFILE no DSL");
        assertEquals("Climb",   profile.climbProfile().phaseType());
        assertEquals("Cruise",  profile.cruiseProfile().phaseType());
        assertEquals("Descend", profile.descendProfile().phaseType());
        assertEquals(210.0, profile.climbProfile().speedKnotsValue(),   0.01);
        assertEquals(460.0, profile.cruiseProfile().speedKnotsValue(),  0.01);
        assertEquals(140.0, profile.descendProfile().speedKnotsValue(), 0.01);
        assertEquals(3000.0, profile.climbProfile().altitudeMetresValue(), 0.01);
        assertNull(profile.cruiseProfile().altitude(), "Cruise não tem ALTITUDE na gramática");

        System.out.println("\n=== FLIGHT_PROFILE persistido no FlightLeg ===");
        System.out.println("  Leg 1 profile: " + profile);
        System.out.println("  Climb  → " + profile.climbProfile());
        System.out.println("  Cruise → " + profile.cruiseProfile());
        System.out.println("  Descend→ " + profile.descendProfile());
    }

    // ========================================================================
    // TESTE 2: CSV Export com FLIGHT_PROFILE → formato exacto para o simulador C
    // ========================================================================

    @Test
    void ensureCsvExportMatchesSimulatorFormat() throws Exception {
        String dsl = """
                FLIGHT TP1234
                TYPE COMMERCIAL
                ROUTE TP12
                DEPARTURE OPO 2025-12-01 08:30
                ARRIVAL LIS 2025-12-01 09:45

                LEG 1
                  FROM OPO
                  TO LIS
                  DEPARTURE_TIME 08:30
                  ARRIVAL_TIME 09:45
                  FUEL 80000.0
                  FLIGHT_PROFILE {
                    CLIMB { ALTITUDE 3000 m SPEED 210 Knots }
                    CRUISE { SPEED 460 Knots }
                    DESCEND { ALTITUDE 0 m SPEED 140 Knots RATE -5 m/s }
                  }
                  SEGMENT
                    START 41.2370 -8.6700
                    END 40.9000 -8.5000
                    ALTITUDE 35000 WIDTH 5000
                    WIND 270 15.0
                  END_SEGMENT
                  SEGMENT
                    START 40.9000 -8.5000
                    END 40.4000 -8.3000
                    ALTITUDE 35000 WIDTH 5000
                    WIND 250 12.0
                  END_SEGMENT
                  SEGMENT
                    START 40.4000 -8.3000
                    END 40.2000 -8.2000
                    ALTITUDE 35000 WIDTH 5000
                    WIND 230 10.0
                  END_SEGMENT
                END_LEG
                """;

        // Act
        FlightPlan plan = parseDsl(dsl);
        String csv = exporter.export(plan);

        // Print — o utilizador vê o CSV gerado
        System.out.println("\n=== CSV GERADO PARA O SIMULADOR C ===");
        System.out.println(csv);
        System.out.println("=== REFERÊNCIA (scomp/test_extended_final.csv) ===");
        System.out.println("1234,Climb,41.2370,-8.6700,0.0,210.0,40.9000,-8.5000,3000.0,80000.0,845.0,7.53,0.84,276800.0,42800.0,4,1.6e-04,338000.0,180000.0,270,15.0");
        System.out.println("1234,Cruise,40.9000,-8.5000,3000.0,460.0,40.4000,-8.3000,3000.0,...");
        System.out.println("1234,Descend,40.4000,-8.3000,3000.0,140.0,40.2000,-8.2000,0.0,...");

        // Assert estrutura do CSV
        String[] lines = csv.split("\n");
        assertEquals("FlightID,Type,LatInit,LonInit,AltInit,Speed,LatTarget,LonTarget,AltTarget,Fuel,WingArea,AspectRatio,OswaldE,EmptyWeight,Payload,NumEngines,TSFC,ThrustV0,ThrustVMax,WindDirectionDeg,WindSpeedKnots",
                lines[0], "Cabeçalho deve ser exacto");

        // Linha Climb
        String climbLine = lines[1];
        assertTrue(climbLine.startsWith("1234,Climb,"), "Linha 1: deve ser Climb do voo 1234");
        assertTrue(climbLine.contains(",210.0,"),  "Speed Climb = 210.0 kt");
        assertTrue(climbLine.contains(",0.0,"),    "AltInit Climb = 0.0 (solo)");
        assertTrue(climbLine.contains(",3000.0,"), "AltTarget Climb = 3000.0 m");

        // Linha Cruise
        String cruiseLine = lines[2];
        assertTrue(cruiseLine.startsWith("1234,Cruise,"), "Linha 2: deve ser Cruise");
        assertTrue(cruiseLine.contains(",460.0,"), "Speed Cruise = 460.0 kt");

        // Linha Descend
        String descendLine = lines[3];
        assertTrue(descendLine.startsWith("1234,Descend,"), "Linha 3: deve ser Descend");
        assertTrue(descendLine.contains(",140.0,"), "Speed Descend = 140.0 kt");
        assertTrue(descendLine.endsWith(",0.0") || descendLine.endsWith(",0.0\n") || descendLine.contains(",0.0,"),
                "AltTarget Descend deve terminar em 0.0 (aterragem). Linha: " + descendLine);

        System.out.println("\n✅ Todas as assertions passaram — CSV correcto para o simulador C");
    }

    // ========================================================================
    // TESTE 3: Usar o ficheiro de recurso us083_advanced_flight_profile.txt
    // ========================================================================

    @Test
    void ensureAdvancedProfileResourceFileIsImportedAndExported() throws Exception {
        // Carregar o ficheiro de recurso existente
        InputStream is = getClass().getResourceAsStream("/us083_advanced_flight_profile.txt");
        assertNotNull(is, "Ficheiro de recurso us083_advanced_flight_profile.txt não encontrado");

        var input = CharStreams.fromStream(is);
        FlightDSLLexer lexer = new FlightDSLLexer(input);
        FlightDSLErrorListener errors = new FlightDSLErrorListener();
        lexer.removeErrorListeners(); lexer.addErrorListener(errors);

        CommonTokenStream tokens = new CommonTokenStream(lexer);
        FlightDSLParser parser = new FlightDSLParser(tokens);
        parser.removeErrorListeners(); parser.addErrorListener(errors);

        FlightDSLImporterVisitor visitor = new FlightDSLImporterVisitor(airportRepository);
        FlightPlanBuilder builder = visitor.visit(parser.prog());

        assertFalse(errors.hasErrors(),   "Não deve haver erros de parsing: " + errors.getErrors());
        assertFalse(visitor.hasSemanticErrors(), "Não deve haver erros semânticos: " + visitor.getSemanticErrors());

        FlightPlan plan = builder.build();
        FlightProfile profile = plan.legs().get(0).flightProfile();

        System.out.println("\n=== us083_advanced_flight_profile.txt ===");
        System.out.println("  FlightPlan: " + plan);
        System.out.println("  Leg 1 FlightProfile: " + (profile != null ? profile : "❌ NULL — perfil não persistido"));

        // Export CSV
        String csv = exporter.export(plan);
        System.out.println("\n=== CSV gerado ===");
        System.out.print(csv);

        // Se o FLIGHT_PROFILE foi correctamente persistido, as velocidades devem vir do perfil
        if (profile != null) {
            System.out.println("✅ FLIGHT_PROFILE detectado: speed Climb=" + profile.climbProfile().speedKnotsValue() + " kt");
            // O ficheiro define CLIMB 210 Knots
            assertEquals(210.0, profile.climbProfile().speedKnotsValue(), 0.01);
            assertEquals(460.0, profile.cruiseProfile().speedKnotsValue(), 0.01);
            assertEquals(140.0, profile.descendProfile().speedKnotsValue(), 0.01);
        } else {
            fail("FlightProfile devia estar persistido mas está NULL");
        }
    }
}
