package eapli.exemplo.flightplanmanagement.application.antlr;

import eapli.exemplo.airportmanagement.domain.Airport;
import eapli.exemplo.airportmanagement.domain.IataCode;
import eapli.exemplo.airportmanagement.repositories.AirportRepository;
import eapli.exemplo.flightplanmanagement.antlr.FlightDSLLexer;
import eapli.exemplo.flightplanmanagement.antlr.FlightDSLParser;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.junit.jupiter.api.Test;

import java.io.InputStream;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class FlightDSLSemanticValidationTest {

    @Test
    public void ensureAllSemanticErrorsAreCollected() throws Exception {
        // Arrange
        InputStream is = getClass().getResourceAsStream("/us083_multiple_semantic_errors.txt");
        assertNotNull(is, "Test file us083_multiple_semantic_errors.txt not found");

        AirportRepository mockRepo = mock(AirportRepository.class);
        Airport dummyAirport = mock(Airport.class);

        // Configuração: XXX e YYY não existem (erro), LIS e OPO existem (sucesso)
        when(mockRepo.ofIdentity(new IataCode("XXX"))).thenReturn(Optional.empty());
        when(mockRepo.ofIdentity(new IataCode("YYY"))).thenReturn(Optional.empty());
        when(mockRepo.ofIdentity(new IataCode("LIS"))).thenReturn(Optional.of(dummyAirport));
        when(mockRepo.ofIdentity(new IataCode("OPO"))).thenReturn(Optional.of(dummyAirport));

        FlightDSLLexer lexer = new FlightDSLLexer(CharStreams.fromStream(is));
        FlightDSLParser parser = new FlightDSLParser(new CommonTokenStream(lexer));
        FlightDSLParser.ProgContext tree = parser.prog();



        FlightDSLImporterVisitor visitor = new FlightDSLImporterVisitor(mockRepo);
        FlightDSLMetricsListener listener = new FlightDSLMetricsListener();

        // Act
        assertDoesNotThrow(() -> {
            // Traverse with Visitor
            visitor.visit(tree);
            
            // Traverse with Listener
            org.antlr.v4.runtime.tree.ParseTreeWalker walker = new org.antlr.v4.runtime.tree.ParseTreeWalker();
            walker.walk(listener, tree);
        }, "The visitor and listener should degrade gracefully and not throw exceptions.");

        // Assert
        assertTrue(visitor.hasSemanticErrors(), "Visitor should have semantic errors");
        List<String> errors = visitor.getSemanticErrors();
        
        assertEquals(4, errors.size(), "Should have collected exactly 4 semantic errors");

        // Verify that the error messages contain the line reference
        for (String error : errors) {
            assertTrue(error.contains("Line"), "Error message should contain 'Line': " + error);
        }
    }
}
