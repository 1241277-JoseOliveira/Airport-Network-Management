package eapli.exemplo.tcpserver.session;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class SessionManagerTest {

    private SessionManager sessionManager;

    @BeforeEach
    void setUp() {
        // Since it's a singleton, we use getInstance
        sessionManager = SessionManager.getInstance();
    }

    @Test
    void ensureCreateSessionGeneratesValidToken() {
        // Arrange
        String username = "testUser";
        String role = "ADMIN";

        // Act
        String token = sessionManager.createSession(username, role);

        // Assert
        assertNotNull(token);
        assertFalse(token.isEmpty());
        
        Optional<SessionManager.Session> sessionOpt = sessionManager.validate(token);
        assertTrue(sessionOpt.isPresent());
        
        SessionManager.Session session = sessionOpt.get();
        assertEquals(username, session.username());
        assertEquals(role, session.role());
    }

    @Test
    void ensureValidateReturnsEmptyForUnknownToken() {
        // Arrange
        String unknownToken = "not-a-real-token";

        // Act
        Optional<SessionManager.Session> sessionOpt = sessionManager.validate(unknownToken);

        // Assert
        assertFalse(sessionOpt.isPresent());
    }

    @Test
    void ensureValidateReturnsEmptyForNullOrEmptyToken() {
        // Act & Assert
        assertFalse(sessionManager.validate(null).isPresent());
        assertFalse(sessionManager.validate("").isPresent());
        assertFalse(sessionManager.validate("   ").isPresent());
    }

    @Test
    void ensureInvalidateRemovesSession() {
        // Arrange
        String token = sessionManager.createSession("userToInvalidate", "USER");
        assertTrue(sessionManager.validate(token).isPresent());

        // Act
        sessionManager.invalidate(token);

        // Assert
        assertFalse(sessionManager.validate(token).isPresent());
    }
    
    @Test
    void ensureInvalidateNullDoesNotThrow() {
        // Act & Assert
        assertDoesNotThrow(() -> sessionManager.invalidate(null));
    }
}
