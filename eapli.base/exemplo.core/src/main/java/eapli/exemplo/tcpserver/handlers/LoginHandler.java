package eapli.exemplo.tcpserver.handlers;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import eapli.exemplo.tcpserver.protocol.TcpRequest;
import eapli.exemplo.tcpserver.protocol.TcpResponse;
import eapli.exemplo.tcpserver.session.SessionManager;
import eapli.exemplo.usermanagement.domain.AlSafeRoles;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import eapli.framework.infrastructure.authz.application.UserSession;
import eapli.framework.infrastructure.authz.domain.model.Role;

import java.util.Arrays;
import java.util.Optional;
import java.util.Set;

/**
 * Handles LOGIN requests for the TCP server.
 *
 * <p>Validates credentials via the EAPLI AuthzRegistry, checks that the
 * authenticated user carries an allowed role
 * ({@code AIR_TRANSPORT_COMPANY_COLLABORATOR} or {@code PILOT}), and on
 * success creates a session returning the UUID token to the caller.</p>
 */
public class LoginHandler {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    /** Roles that are permitted to connect through the TCP remote channel. */
    private static final Set<String> ALLOWED_ROLES = Set.of(
            AlSafeRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR.toString(),
            AlSafeRoles.PILOT.toString(),
            AlSafeRoles.WEATHER_PERSON.toString()
    );

    /**
     * Processes a LOGIN request.
     *
     * @param request the incoming {@link TcpRequest}; must contain a {@code data}
     *                node with {@code username} and {@code password} fields.
     * @return a {@link TcpResponse} with status {@code OK} (containing the session
     *         token), {@code ERROR} for invalid credentials, or
     *         {@code UNAUTHORIZED} for disallowed roles.
     */
    public TcpResponse handle(final TcpRequest request) {
        final JsonNode data = request.data();

        if (data == null || !data.has("username") || !data.has("password")) {
            return TcpResponse.error("Request data must contain 'username' and 'password'");
        }

        final String username = data.get("username").asText();
        final String password = data.get("password").asText();

        if (username.isBlank() || password.isBlank()) {
            return TcpResponse.error("Invalid credentials");
        }

        // Authenticate the user using username and password
        final Optional<UserSession> maybeSession =
                AuthzRegistry.authenticationService().authenticate(username, password);

        if (maybeSession.isPresent()) {
            final UserSession session = maybeSession.get();

            // Check if the authenticated user has any of the allowed roles (compared by role name)
            final Optional<String> matchedRole = session.authenticatedUser().roleTypes().stream()
                    .map(Role::toString)
                    .filter(ALLOWED_ROLES::contains)
                    .findFirst();

            if (matchedRole.isPresent()) {
                final String roleStr = matchedRole.get();
                final String token = SessionManager.getInstance().createSession(username, roleStr);

                eapli.exemplo.tcpserver.logging.UdpLogger.log("LOGIN_SUCCESS", username, request.clientIp(), request.clientPort(), eapli.exemplo.tcpserver.logging.UdpLogger.mapRoleToService(roleStr));

                return TcpResponse.ok(
                        "Login successful. Welcome, " + username + "!",
                        MAPPER.createObjectNode()
                              .put("token", token)
                              .put("role", roleStr)
                );
            } else {
                // User has valid credentials but lacks the permissions (role) for remote access
                eapli.exemplo.tcpserver.logging.UdpLogger.log("LOGIN_FAIL", username, request.clientIp(), request.clientPort(), "UNKNOWN");
                System.out.println("[LoginHandler] User " + username + " lacks allowed TCP roles. Roles held: " + session.authenticatedUser().roleTypes());
                return TcpResponse.unauthorized();
            }
        }

        // Authentication failed due to invalid credentials
        eapli.exemplo.tcpserver.logging.UdpLogger.log("LOGIN_FAIL", username, request.clientIp(), request.clientPort(), "UNKNOWN");
        System.out.println("[LoginHandler] Authentication failed for user: " + username);
        return TcpResponse.error("Invalid credentials");
    }
}
