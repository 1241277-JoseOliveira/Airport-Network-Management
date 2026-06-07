package eapli.exemplo.tcpclient.session;

import eapli.exemplo.tcpclient.connection.TcpClientConnection;
import eapli.exemplo.tcpserver.protocol.TcpRequest;
import eapli.exemplo.tcpserver.protocol.TcpResponse;

import java.io.IOException;

/**
 * Represents an authenticated client session with the TCP server.
 *
 * <p>After a successful LOGIN the server returns a UUID token that must be
 * included in every subsequent request. This class stores that token and
 * provides a typed façade for the most common session operations (check auth,
 * logout).</p>
 *
 * <p>It is intentionally role-agnostic — the same class is reused by the ATCC
 * client (US78), the Weather Person client (US44), and the Pilot client
 * (US86).</p>
 *
 * <h3>Lifecycle</h3>
 * <pre>{@code
 *   TcpClientSession session = new TcpClientSession(connection);
 *   // After LoginUI sets the token:
 *   session.setToken("uuid-from-server");
 *   if (session.isAuthenticated()) { ... }
 *   session.logout();
 * }</pre>
 */
public class TcpClientSession {

    private final TcpClientConnection connection;
    private String token;

    /**
     * @param connection the live connection (must already be connected)
     */
    public TcpClientSession(final TcpClientConnection connection) {
        this.connection = connection;
    }

    /**
     * Returns the active session token, or {@code null} if not yet
     * authenticated.
     */
    public String token() {
        return token;
    }

    /**
     * Stores the token obtained from the server after a successful LOGIN.
     *
     * @param token the UUID token (not blank)
     */
    public void setToken(final String token) {
        if (token == null || token.isBlank()) {
            throw new IllegalArgumentException("Token must not be blank");
        }
        this.token = token;
    }

    /**
     * Returns {@code true} if this session holds a valid token.
     */
    public boolean isAuthenticated() {
        return token != null && !token.isBlank();
    }

    /**
     * Sends a LOGOUT request to the server, clears the local token, and
     * disconnects. Safe to call even when not authenticated.
     *
     * @return the server response (for informational display)
     */
    public TcpResponse logout() {
        if (!isAuthenticated()) {
            connection.disconnect();
            return TcpResponse.error("Not authenticated");
        }

        TcpResponse response;
        try {
            final TcpRequest logoutRequest = TcpRequest.fromJson(
                    "{\"action\":\"LOGOUT\",\"token\":\"" + token + "\"}");
            response = connection.send(logoutRequest);
        } catch (final IOException e) {
            response = TcpResponse.error("Network error during logout: " + e.getMessage());
        } finally {
            token = null;
            connection.disconnect();
        }
        return response;
    }

    /**
     * Returns the underlying connection (for sending application-level
     * requests with the current token).
     */
    public TcpClientConnection connection() {
        return connection;
    }
}
