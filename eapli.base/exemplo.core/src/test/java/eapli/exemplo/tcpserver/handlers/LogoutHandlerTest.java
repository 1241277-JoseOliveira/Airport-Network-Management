package eapli.exemplo.tcpserver.handlers;

import eapli.exemplo.tcpserver.protocol.TcpRequest;
import eapli.exemplo.tcpserver.protocol.TcpResponse;
import eapli.exemplo.tcpserver.session.SessionManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link LogoutHandler}.
 *
 * <p>LoginHandler cannot be unit-tested without a running AuthzRegistry / JPA
 * context; those tests belong in integration scope. LogoutHandler, however,
 * only depends on {@link SessionManager} which is a pure in-memory singleton,
 * making it fully testable without infrastructure.</p>
 */
class LogoutHandlerTest {

    private LogoutHandler handler;

    @BeforeEach
    void setUp() {
        handler = new LogoutHandler();
    }

    // ── helpers ──────────────────────────────────────────────────────────────

    /** Inserts a real session into the SessionManager and returns its token. */
    private String seedSession(final String username, final String role) {
        return SessionManager.getInstance().createSession(username, role);
    }

    private TcpRequest buildRequest(final String action, final String token) {
        return TcpRequest.fromJson(
                "{\"action\":\"" + action + "\",\"token\":\"" + token + "\"}");
    }

    // ── tests ─────────────────────────────────────────────────────────────────

    @Test
    void ensureLogoutWithValidTokenSucceeds() {
        // Arrange
        final String token = seedSession("alice", "PILOT");

        // Act
        final TcpResponse response = handler.handle(buildRequest("LOGOUT", token));

        // Assert
        assertEquals("OK", response.status());
        assertEquals("Logged out successfully", response.message());
    }

    @Test
    void ensureLogoutInvalidatesSession() {
        // Arrange
        final String token = seedSession("bob", "AIR_TRANSPORT_COMPANY_COLLABORATOR");

        // Act
        handler.handle(buildRequest("LOGOUT", token));

        // Assert — the session must no longer be valid
        assertTrue(SessionManager.getInstance().validate(token).isEmpty(),
                "Session should be removed after logout");
    }

    @Test
    void ensureLogoutWithUnknownTokenReturnsUnauthorized() {
        // Arrange — token never created
        final String token = "00000000-0000-0000-0000-000000000000";

        // Act
        final TcpResponse response = handler.handle(buildRequest("LOGOUT", token));

        // Assert
        assertEquals("UNAUTHORIZED", response.status());
    }

    @Test
    void ensureLogoutWithNullTokenReturnsUnauthorized() {
        // Arrange
        final TcpRequest request = TcpRequest.fromJson("{\"action\":\"LOGOUT\"}");

        // Act
        final TcpResponse response = handler.handle(request);

        // Assert
        assertEquals("UNAUTHORIZED", response.status());
    }

    @Test
    void ensureDoubleLogoutReturnsUnauthorized() {
        // Arrange
        final String token = seedSession("charlie", "PILOT");
        handler.handle(buildRequest("LOGOUT", token)); // first logout

        // Act
        final TcpResponse second = handler.handle(buildRequest("LOGOUT", token));

        // Assert — second attempt must fail
        assertEquals("UNAUTHORIZED", second.status());
    }
}
