package eapli.exemplo.tcpserver.server;

import eapli.exemplo.tcpserver.handlers.LoginHandler;
import eapli.exemplo.tcpserver.handlers.LogoutHandler;
import eapli.exemplo.tcpserver.protocol.TcpRequest;
import eapli.exemplo.tcpserver.protocol.TcpResponse;

/**
 * Routes an incoming {@link TcpRequest} to the appropriate handler based on
 * the {@code action} field.
 *
 * <p>This is intentionally kept as a <em>stub</em> — only LOGIN and LOGOUT are
 * wired for now. Additional handlers for domain operations (aircraft, routes,
 * pilots …) will be registered here in subsequent sprints.</p>
 */
public class MessageDispatcher {

    private final LoginHandler loginHandler = new LoginHandler();
    private final LogoutHandler logoutHandler = new LogoutHandler();

    /**
     * Dispatches the request to the correct handler.
     *
     * @param request the parsed incoming request (never {@code null})
     * @return the response to send back to the client
     */
    public TcpResponse dispatch(final TcpRequest request) {
        final String action = request.action() == null ? "" : request.action().toUpperCase();

        return switch (action) {
            case "LOGIN"  -> loginHandler.handle(request);
            case "LOGOUT" -> logoutHandler.handle(request);
            // ─── Future handlers go here ─────────────────────────────────────
            // case "LIST_AIRCRAFT"  -> new ListAircraftHandler().handle(request);
            // case "LIST_ROUTES"    -> new ListFlightRoutesHandler().handle(request);
            // ─────────────────────────────────────────────────────────────────
            default -> TcpResponse.error("Unknown action: " + request.action());
        };
    }
}
