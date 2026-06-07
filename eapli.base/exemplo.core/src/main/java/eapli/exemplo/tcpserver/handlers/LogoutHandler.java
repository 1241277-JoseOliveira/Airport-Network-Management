package eapli.exemplo.tcpserver.handlers;

import eapli.exemplo.tcpserver.protocol.TcpRequest;
import eapli.exemplo.tcpserver.protocol.TcpResponse;
import eapli.exemplo.tcpserver.session.SessionManager;

/**
 * Handles LOGOUT requests for the TCP server.
 *
 * <p>Validates that the token in the request corresponds to an active session,
 * invalidates it, and returns a confirmation response.</p>
 */
public class LogoutHandler {

    /**
     * Processes a LOGOUT request.
     *
     * @param request the incoming {@link TcpRequest}; the token field must
     *                reference an active session.
     * @return a {@link TcpResponse} with status {@code OK} on success, or
     *         {@code UNAUTHORIZED} if the token is absent or unknown.
     */
    public TcpResponse handle(final TcpRequest request) {
        final String token = request.token();

        if (SessionManager.getInstance().validate(token).isEmpty()) {
            return TcpResponse.unauthorized();
        }

        SessionManager.getInstance().invalidate(token);
        return TcpResponse.ok("Logged out successfully");
    }
}
