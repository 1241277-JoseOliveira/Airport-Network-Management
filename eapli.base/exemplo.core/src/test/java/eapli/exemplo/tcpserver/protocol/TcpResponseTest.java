package eapli.exemplo.tcpserver.protocol;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TcpResponseTest {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    @Test
    void ensureOkResponseWithoutDataIsCorrect() {
        // Arrange & Act
        TcpResponse response = TcpResponse.ok("Success message");

        // Assert
        assertEquals("OK", response.status());
        assertEquals("Success message", response.message());
        assertNull(response.data());
        
        String json = response.toJson();
        assertTrue(json.contains("\"status\":\"OK\""));
        assertTrue(json.contains("\"message\":\"Success message\""));
        assertFalse(json.contains("\"data\"")); // NON_NULL include
    }

    @Test
    void ensureOkResponseWithDataIsCorrect() throws Exception {
        // Arrange
        JsonNode data = MAPPER.readTree("{\"id\":123}");
        
        // Act
        TcpResponse response = TcpResponse.ok("Success", data);

        // Assert
        assertEquals("OK", response.status());
        assertEquals("Success", response.message());
        assertNotNull(response.data());
        assertEquals(123, response.data().get("id").asInt());
        
        String json = response.toJson();
        assertTrue(json.contains("\"data\":{\"id\":123}"));
    }

    @Test
    void ensureErrorResponseIsCorrect() {
        // Arrange & Act
        TcpResponse response = TcpResponse.error("Error message");

        // Assert
        assertEquals("ERROR", response.status());
        assertEquals("Error message", response.message());
        assertNull(response.data());
    }

    @Test
    void ensureUnauthorizedResponseIsCorrect() {
        // Arrange & Act
        TcpResponse response = TcpResponse.unauthorized();

        // Assert
        assertEquals("UNAUTHORIZED", response.status());
        assertNotNull(response.message());
        assertNull(response.data());
    }
}
