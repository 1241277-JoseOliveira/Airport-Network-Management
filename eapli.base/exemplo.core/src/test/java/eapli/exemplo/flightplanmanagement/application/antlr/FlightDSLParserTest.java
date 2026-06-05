package eapli.exemplo.flightplanmanagement.application.antlr;

import eapli.exemplo.airportmanagement.domain.*;
import eapli.exemplo.aircontrolarea.domain.AreaCode;
import eapli.exemplo.airportmanagement.repositories.AirportRepository;
import eapli.exemplo.flightplanmanagement.antlr.FlightDSLLexer;
import eapli.exemplo.flightplanmanagement.antlr.FlightDSLParser;
import eapli.exemplo.flightplanmanagement.domain.FlightPlan;
import eapli.exemplo.flightplanmanagement.domain.FlightPlanBuilder;
import eapli.exemplo.flightplanmanagement.domain.FlightPlanStatus;
import org.antlr.v4.runtime.CharStream;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.misc.ParseCancellationException;
import org.antlr.v4.runtime.tree.ParseTree;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * Testes de integração do pipeline completo de compilação ANTLR4:
 * Análise Léxica (Lexer) → Análise Sintática (Parser) → Análise Semântica (Visitor)
 *
 * Usa Mockito para simular o AirportRepository (Análise Semântica dependente do contexto).
 */
class FlightDSLParserTest {

    private AirportRepository airportRepository;

    @BeforeEach
    void setUp() {
        airportRepository = Mockito.mock(AirportRepository.class);
        Airport realAirport = new Airport(
                new IataCode("OPO"), new IcaoCode("LPPR"),
                new AirportLocation("Porto Airport", "Porto", new CountryCode("PT")),
                new Coordinates(41.2370, -8.6700), new Elevation(69.0), new AreaCode("EUR02"));
        // Simular que todos os aeroportos existem na BD (para testes de parsing)
        when(airportRepository.ofIdentity(any(IataCode.class)))
                .thenReturn(Optional.of(realAirport));
    }

    // --- Helper para executar o pipeline ---

    private FlightPlan executarPipeline(String dslInput) {
        // 1. Análise Léxica
        CharStream input = CharStreams.fromString(dslInput);
        FlightDSLLexer lexer = new FlightDSLLexer(input);
        lexer.removeErrorListeners();
        lexer.addErrorListener(ThrowingErrorListener.INSTANCE);

        // 2. Análise Sintática
        CommonTokenStream tokens = new CommonTokenStream(lexer);
        FlightDSLParser parser = new FlightDSLParser(tokens);
        parser.removeErrorListeners();
        parser.addErrorListener(ThrowingErrorListener.INSTANCE);
        ParseTree tree = parser.prog();

        // 3. Análise Semântica (Visitor)
        FlightDSLImporterVisitor visitor = new FlightDSLImporterVisitor(airportRepository);
        FlightPlanBuilder builder = visitor.visit(tree);

        if (visitor.hasSemanticErrors()) {
            throw new IllegalArgumentException("Erros semânticos: " + String.join(", ", visitor.getSemanticErrors()));
        }

        // 4. Construção do domínio
        return builder.build();
    }

    // ========================================================================
    // TESTES DE DSL VÁLIDA
    // ========================================================================

    @Test
    void ensureValidDSLProducesFlightPlan() {
        String dsl = """
                FLIGHT TP1234
                TYPE regular
                ROUTE TP12
                DEPARTURE OPO 2025-12-01 08:30
                ARRIVAL LIS 2025-12-01 09:45
                
                LEG 1
                  FROM OPO
                  TO LIS
                  DEPARTURE_TIME 08:30
                  ARRIVAL_TIME 09:45
                  FUEL 4500.0
                  SEGMENT
                    START 41.2370 -8.6700
                    END 38.7813 -9.1359
                    ALTITUDE 35000 WIDTH 5000
                    WIND 270 15.0
                  END_SEGMENT
                END_LEG
                """;

        FlightPlan plan = executarPipeline(dsl);

        assertNotNull(plan);
        assertEquals("TP1234", plan.flightDesignator().toString());
        assertEquals(FlightPlanStatus.DRAFT, plan.status());
        assertEquals(1, plan.legs().size());
        assertEquals(1, plan.legs().get(0).segments().size());
    }

    @Test
    void ensureMultiSegmentLegIsParsedCorrectly() {
        String dsl = """
                FLIGHT BA25
                TYPE regular
                ROUTE BA25
                DEPARTURE OPO 2025-12-01 08:00
                ARRIVAL LIS 2025-12-01 10:00
                
                LEG 1
                  FROM OPO
                  TO LIS
                  DEPARTURE_TIME 08:00
                  ARRIVAL_TIME 10:00
                  FUEL 6000.0
                  SEGMENT
                    START 41.2370 -8.6700
                    END 40.0000 -8.0000
                    ALTITUDE 35000 WIDTH 5000
                    ALTITUDE 36000 WIDTH 5000
                    WIND 270 15.0
                  END_SEGMENT
                  SEGMENT
                    START 40.0000 -8.0000
                    END 38.7813 -9.1359
                    ALTITUDE 35000 WIDTH 5000
                    WIND 250 12.5
                  END_SEGMENT
                END_LEG
                """;

        FlightPlan plan = executarPipeline(dsl);

        assertEquals(1, plan.legs().size());
        assertEquals(2, plan.legs().get(0).segments().size());
        // Verificar que o segmento tem 2 altitude slots
        assertEquals(2, plan.legs().get(0).segments().get(0).altitudeSlots().size());
    }

    @Test
    void ensureAdvancedFlightProfileIsParsedCorrectly() throws Exception {
        // Teste Sintático (Apenas garantir que o parser corre sem erros na nova gramática)
        java.io.InputStream is = getClass().getResourceAsStream("/us083_advanced_flight_profile.txt");
        assertNotNull(is, "Test file us083_advanced_flight_profile.txt not found");

        org.antlr.v4.runtime.CharStream input = org.antlr.v4.runtime.CharStreams.fromStream(is);
        FlightDSLLexer lexer = new FlightDSLLexer(input);
        
        // Vamos usar o nosso custom listener para capturar erros sintáticos
        FlightDSLErrorListener errorListener = new FlightDSLErrorListener();
        
        lexer.removeErrorListeners();
        lexer.addErrorListener(errorListener);
        
        CommonTokenStream tokens = new CommonTokenStream(lexer);
        FlightDSLParser parser = new FlightDSLParser(tokens);
        
        parser.removeErrorListeners();
        parser.addErrorListener(errorListener);
        
        // Iniciar parsing
        parser.prog();
        
        // Asserção
        assertFalse(errorListener.hasErrors(), "Grammar should parse the advanced flight profile without syntax errors");
    }

    // ========================================================================
    // TESTES DE ERROS LÉXICOS (Caracteres não reconhecidos)
    // ========================================================================

    @Test
    void ensureLexerErrorOnInvalidCharacter() {
        String dsl = """
                FLIGHT TP@1234
                DEPARTURE OPO 2025-12-01 08:30
                ARRIVAL LIS 2025-12-01 09:30
                LEG 1
                  FROM OPO
                  TO LIS
                  DEPARTURE_TIME 08:30
                  ARRIVAL_TIME 09:30
                  FUEL 4500.0
                  SEGMENT
                    START 41.0 -8.0
                    END 39.0 -9.0
                    ALTITUDE 35000
                    WIND 270 15.0
                  END_SEGMENT
                END_LEG
                """;

        assertThrows(ParseCancellationException.class, () -> executarPipeline(dsl));
    }

    // ========================================================================
    // TESTES DE ERROS SINTÁTICOS (Estrutura inválida)
    // ========================================================================

    @Test
    void ensureParserErrorOnMissingLeg() {
        String dsl = """
                FLIGHT TP1234
                DEPARTURE OPO 2025-12-01 08:30
                ARRIVAL LIS 2025-12-01 09:30
                """;
        // Falta o LEG obrigatório (leg+)

        assertThrows(ParseCancellationException.class, () -> executarPipeline(dsl));
    }

    @Test
    void ensureParserErrorOnMissingEndLeg() {
        String dsl = """
                FLIGHT TP1234
                DEPARTURE OPO 2025-12-01 08:30
                ARRIVAL LIS 2025-12-01 09:30
                LEG 1
                  FROM OPO
                  TO LIS
                  DEPARTURE_TIME 08:30
                  ARRIVAL_TIME 09:30
                  FUEL 4500.0
                  SEGMENT
                    START 41.0 -8.0
                    END 39.0 -9.0
                    ALTITUDE 35000
                    WIND 270 15.0
                  END_SEGMENT
                """;
        // Falta o END_LEG

        assertThrows(ParseCancellationException.class, () -> executarPipeline(dsl));
    }

    // ========================================================================
    // TESTES DE ERROS SEMÂNTICOS
    // ========================================================================

    @Test
    void ensureSemanticErrorOnNonExistentAirport() {
        // Simular que o aeroporto "XYZ" NÃO existe na BD
        when(airportRepository.ofIdentity(new IataCode("XYZ")))
                .thenReturn(Optional.empty());

        String dsl = """
                FLIGHT TP1234
                TYPE regular
                ROUTE TP12
                DEPARTURE XYZ 2025-12-01 08:30
                ARRIVAL LIS 2025-12-01 09:30
                LEG 1
                  FROM XYZ
                  TO LIS
                  DEPARTURE_TIME 08:30
                  ARRIVAL_TIME 09:30
                  FUEL 4500.0
                  SEGMENT
                    START 41.0 -8.0
                    END 39.0 -9.0
                    ALTITUDE 35000 WIDTH 5000
                    WIND 270 15.0
                  END_SEGMENT
                END_LEG
                """;

        assertThrows(IllegalArgumentException.class, () -> executarPipeline(dsl));
    }

    @Test
    void ensureSemanticErrorOnInvalidCoordinates() {
        String dsl = """
                FLIGHT TP1234
                TYPE regular
                ROUTE TP12
                DEPARTURE OPO 2025-12-01 08:30
                ARRIVAL LIS 2025-12-01 09:30
                LEG 1
                  FROM OPO
                  TO LIS
                  DEPARTURE_TIME 08:30
                  ARRIVAL_TIME 09:30
                  FUEL 4500.0
                  SEGMENT
                    START 91.0000 -8.0000
                    END 39.0000 -9.0000
                    ALTITUDE 35000 WIDTH 5000
                    WIND 270 15.0
                  END_SEGMENT
                END_LEG
                """;
        // Latitude 91.0 está fora do intervalo [-90, 90]

        assertThrows(IllegalArgumentException.class, () -> executarPipeline(dsl));
    }

    @Test
    void ensureDSLWithCommentsIsParsedCorrectly() {
        String dsl = """
                // Este é um comentário de linha
                # Este também é um comentário
                FLIGHT TP1234
                TYPE regular
                ROUTE TP12
                DEPARTURE OPO 2025-12-01 08:30
                ARRIVAL LIS 2025-12-01 09:45
                
                LEG 1
                  FROM OPO
                  TO LIS
                  DEPARTURE_TIME 08:30
                  ARRIVAL_TIME 09:45
                  FUEL 4500.0
                  SEGMENT
                    START 41.2370 -8.6700
                    END 38.7813 -9.1359
                    ALTITUDE 35000 WIDTH 5000
                    WIND 270 15.0
                  END_SEGMENT
                END_LEG
                """;

        FlightPlan plan = executarPipeline(dsl);
        assertNotNull(plan);
    }
    /**
     * Testa que o pipeline completo (Lexer → Parser → Visitor) aceita códigos de aeroporto
     * ICAO de 4 letras (ex: LPPR, LPPT).
     *
     * Com a Correcção 1 (IataCode alargado para [A-Za-z]{3,4}), o Visitor semântico
     * passa a aceitar códigos de 4 letras como IataCode válido.
     * O mock do AirportRepository (configurado em setUp()) devolve um aeroporto para
     * qualquer IataCode, pelo que a validação dependente do contexto também passa.
     */
    @Test
    void testValidFlightPlanWithICAOCodes() throws Exception {
        // Arrange
        String dsl = """
                FLIGHT TP1234
                TYPE COMMERCIAL
                ROUTE TP12
                DEPARTURE LPPR 2025-12-01 08:30
                ARRIVAL LPPT 2025-12-01 09:45

                LEG 1
                  FROM LPPR
                  TO LPPT
                  DEPARTURE_TIME 08:30
                  ARRIVAL_TIME 09:45
                  FUEL 4500.0
                  SEGMENT
                    START 41.2370 -8.6700
                    END 40.2000 -8.2000
                    ALTITUDE 35000 WIDTH 5000
                    ALTITUDE 36000 WIDTH 5000
                    WIND 270 15.0
                  END_SEGMENT
                  SEGMENT
                    START 40.2000 -8.2000
                    END 38.7813 -9.1359
                    ALTITUDE 35000 WIDTH 5000
                    WIND 250 12.5
                  END_SEGMENT
                END_LEG
                """;

        // Act — pipeline completo incluindo Visitor semântico
        FlightPlan plan = executarPipeline(dsl);

        // Assert
        assertNotNull(plan, "O plano de voo deve ser criado com códigos ICAO de 4 letras");
        assertEquals("TP1234", plan.flightDesignator().toString());
        assertEquals(1, plan.legs().size());
        assertEquals(2, plan.legs().get(0).segments().size());
    }
}
