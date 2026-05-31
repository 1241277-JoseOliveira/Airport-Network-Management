package eapli.exemplo.tcpserver.protocol;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class TcpRequestTest {

    @Test
    void ensureFromJsonParsesValidJson() {
        // Arrange
        String validJson = "{\"action\":\"LOGIN\",\"token\":\"dummy-token\",\"data\":{\"user\":\"test\"}}";

        // Act
        TcpRequest request = TcpRequest.fromJson(validJson);

        // Assert
        assertNotNull(request);
        assertEquals("LOGIN", request.action());
        assertEquals("dummy-token", request.token());
        assertNotNull(request.data());
        assertEquals("test", request.data().get("user").asText());
    }

    @Test
    void ensureFromJsonParsesNullData() {
        // Arrange
        String validJson = "{\"action\":\"LOGOUT\",\"token\":\"dummy-token\"}";

        // Act
        TcpRequest request = TcpRequest.fromJson(validJson);

        // Assert
        assertNotNull(request);
        assertEquals("LOGOUT", request.action());
        assertEquals("dummy-token", request.token());
        assertNull(request.data());
    }

    @Test
    void ensureFromJsonThrowsOnMalformedJson() {
        // Arrange
        String malformedJson = "{ action : LOGIN }"; // Invalid JSON format

        // Act & Assert
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            TcpRequest.fromJson(malformedJson);
        });
        
        assertTrue(exception.getMessage().contains("Malformed JSON request"));
    }
}
