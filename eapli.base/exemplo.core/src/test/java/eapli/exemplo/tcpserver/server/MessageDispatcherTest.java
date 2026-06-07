package eapli.exemplo.tcpserver.server;

import eapli.exemplo.tcpserver.protocol.TcpRequest;
import eapli.exemplo.tcpserver.protocol.TcpResponse;
import eapli.exemplo.tcpserver.session.SessionManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link MessageDispatcher}.
 *
 * <p>Covers routing for LOGOUT (which is fully in-memory) and the unknown
 * action path. LOGIN routing is tested via integration tests because it
 * requires a live AuthzRegistry.</p>
 */
class MessageDispatcherTest {

    private MessageDispatcher dispatcher;

    @BeforeEach
    void setUp() {
        dispatcher = new MessageDispatcher();
    }

    // ── helpers ──────────────────────────────────────────────────────────────

    private TcpRequest buildRequest(final String action, final String token) {
        final String json = token != null
                ? "{\"action\":\"" + action + "\",\"token\":\"" + token + "\"}"
                : "{\"action\":\"" + action + "\"}";
        return TcpRequest.fromJson(json);
    }

    // ── tests ─────────────────────────────────────────────────────────────────

    @Test
    void ensureDispatchToLogoutWithValidToken() {
        // Arrange — seed a live session
        final String token = SessionManager.getInstance().createSession("testUser", "PILOT");

        // Act
        final TcpResponse response = dispatcher.dispatch(buildRequest("LOGOUT", token));

        // Assert
        assertEquals("OK", response.status());
    }

    @Test
    void ensureDispatchToLogoutWithInvalidTokenReturnsUnauthorized() {
        // Act
        final TcpResponse response = dispatcher.dispatch(
                buildRequest("LOGOUT", "invalid-token-xyz"));

        // Assert
        assertEquals("UNAUTHORIZED", response.status());
    }

    @Test
    void ensureUnknownActionReturnsError() {
        // Act
        final TcpResponse response = dispatcher.dispatch(
                buildRequest("UNKNOWN_ACTION", null));

        // Assert
        assertEquals("ERROR", response.status());
        assertTrue(response.message().contains("Unknown action"));
    }

    @Test
    void ensureActionIsCaseInsensitiveForLogout() {
        // Arrange
        final String token = SessionManager.getInstance().createSession("pilot1", "PILOT");

        // Act — send in lowercase
        final TcpResponse response = dispatcher.dispatch(buildRequest("logout", token));

        // Assert
        assertEquals("OK", response.status());
    }
}
