package eapli.exemplo.tcpserver.session;

import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Thread-safe singleton SessionManager for the TCP server.
 */
public class SessionManager {

    private static final SessionManager INSTANCE = new SessionManager();

    private final ConcurrentHashMap<String, Session> activeSessions;

    private SessionManager() {
        this.activeSessions = new ConcurrentHashMap<>();
    }

    public static SessionManager getInstance() {
        return INSTANCE;
    }

    /**
     * Inner class representing a user's session.
     */
    public static class Session {
        private final String username;
        private final String role;

        public Session(final String username, final String role) {
            this.username = username;
            this.role = role;
        }

        public String username() {
            return username;
        }

        public String role() {
            return role;
        }
    }

    /**
     * Creates a session for a given user and role, returning a secure UUID token.
     *
     * @param username The authenticated user's username
     * @param role     The user's role
     * @return The generated authentication token
     */
    public String createSession(final String username, final String role) {
        final String token = UUID.randomUUID().toString();
        final Session session = new Session(username, role);
        activeSessions.put(token, session);
        return token;
    }

    /**
     * Validates a token and returns the associated Session if it exists.
     *
     * @param token The token to validate
     * @return An Optional containing the Session if valid, or empty if invalid
     */
    public Optional<Session> validate(final String token) {
        if (token == null || token.trim().isEmpty()) {
            return Optional.empty();
        }
        return Optional.ofNullable(activeSessions.get(token));
    }

    /**
     * Invalidates a given token by removing its session.
     *
     * @param token The token to invalidate
     */
    public void invalidate(final String token) {
        if (token != null) {
            activeSessions.remove(token);
        }
    }
}
