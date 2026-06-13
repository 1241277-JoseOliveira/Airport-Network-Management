package eapli.exemplo.tcpweatherperson.session;

import eapli.exemplo.tcpweatherperson.connection.TcpClientConnection;
import eapli.exemplo.tcpserver.protocol.TcpRequest;
import eapli.exemplo.tcpserver.protocol.TcpResponse;

import java.io.IOException;

/**
 * Represents an authenticated client session with the TCP server for the Weather Person client (US44).
 *
 * <p>After a successful LOGIN the server returns a UUID token that must be
 * included in every subsequent request.</p>
 */
public class TcpClientSession {

    private final TcpClientConnection connection;
    private String token;

    public TcpClientSession(final TcpClientConnection connection) {
        this.connection = connection;
    }

    public String token() {
        return token;
    }

    public void setToken(final String token) {
        if (token == null || token.isBlank()) {
            throw new IllegalArgumentException("Token must not be blank");
        }
        this.token = token;
    }

    public boolean isAuthenticated() {
        return token != null && !token.isBlank();
    }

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

    public TcpClientConnection connection() {
        return connection;
    }
}
