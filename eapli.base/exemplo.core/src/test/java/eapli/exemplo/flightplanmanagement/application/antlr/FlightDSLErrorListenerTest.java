package eapli.exemplo.flightplanmanagement.application.antlr;

import eapli.exemplo.flightplanmanagement.antlr.FlightDSLLexer;
import eapli.exemplo.flightplanmanagement.antlr.FlightDSLParser;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.junit.jupiter.api.Test;

import java.io.InputStream;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class FlightDSLErrorListenerTest {

    @Test
    public void ensureLexicalErrorIsCaughtAndFormatted() throws Exception {
        // Arrange
        InputStream is = getClass().getResourceAsStream("/us083_lexical_error.txt");
        assertNotNull(is, "Test file us083_lexical_error.txt not found");
        
        FlightDSLLexer lexer = new FlightDSLLexer(CharStreams.fromStream(is));
        FlightDSLErrorListener errorListener = new FlightDSLErrorListener();
        
        lexer.removeErrorListeners();
        lexer.addErrorListener(errorListener);
        
        FlightDSLParser parser = new FlightDSLParser(new CommonTokenStream(lexer));
        parser.removeErrorListeners();
        parser.addErrorListener(errorListener);
        
        // Act
        parser.prog();
        
        // Assert
        assertTrue(errorListener.hasErrors(), "Expected lexical errors, but none were found");
        List<String> errors = errorListener.getErrors();
        assertFalse(errors.isEmpty());
        
        String firstError = errors.get(0);
        assertTrue(firstError.contains("Line"), "Error message should contain 'Line'");
        assertTrue(firstError.contains("Column"), "Error message should contain 'Column'");
    }

    @Test
    public void ensureSyntacticErrorIsCaughtAndFormatted() throws Exception {
        // Arrange
        InputStream is = getClass().getResourceAsStream("/us083_syntactic_error.txt");
        assertNotNull(is, "Test file us083_syntactic_error.txt not found");
        
        FlightDSLLexer lexer = new FlightDSLLexer(CharStreams.fromStream(is));
        FlightDSLErrorListener errorListener = new FlightDSLErrorListener();
        
        lexer.removeErrorListeners();
        lexer.addErrorListener(errorListener);
        
        FlightDSLParser parser = new FlightDSLParser(new CommonTokenStream(lexer));
        parser.removeErrorListeners();
        parser.addErrorListener(errorListener);
        
        // Act
        parser.prog();
        
        // Assert
        assertTrue(errorListener.hasErrors(), "Expected syntactic errors, but none were found");
        List<String> errors = errorListener.getErrors();
        assertFalse(errors.isEmpty());
        
        String firstError = errors.get(0);
        assertTrue(firstError.contains("Line"), "Error message should contain 'Line'");
        assertTrue(firstError.contains("Column"), "Error message should contain 'Column'");
    }
}
