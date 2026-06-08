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
    private static final Set<Role> ALLOWED_ROLES = Set.of(
            AlSafeRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR,
            AlSafeRoles.PILOT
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

        // Try each allowed role; the EAPLI Authenticator accepts varargs so we pass
        // all allowed roles in one call — it succeeds if the user has any of them.
        final Optional<UserSession> maybeSession =
                AuthzRegistry.authenticationService().authenticate(
                        username, password,
                        ALLOWED_ROLES.toArray(new Role[0]));

        if (maybeSession.isPresent()) {
            final UserSession session = maybeSession.get();

            // Derive a readable role string from the first matching active role
            final String roleStr = session.authenticatedUser().roleTypes().stream()
                    .filter(ALLOWED_ROLES::contains)
                    .map(Role::toString)
                    .findFirst()
                    .orElse("UNKNOWN");

            final String token = SessionManager.getInstance().createSession(username, roleStr);

            eapli.exemplo.tcpserver.logging.UdpLogger.log("LOGIN_SUCCESS", username, request.clientIp(), request.clientPort(), eapli.exemplo.tcpserver.logging.UdpLogger.mapRoleToService(roleStr));

            return TcpResponse.ok(
                    "Login successful. Welcome, " + username + "!",
                    MAPPER.createObjectNode()
                          .put("token", token)
                          .put("role", roleStr)
            );
        }

        // Authentication failed — check whether the credentials match a *disallowed*
        // role so we can return UNAUTHORIZED instead of a generic error.
        final boolean hasDisallowedRole =
                Arrays.stream(AlSafeRoles.nonUserValues())
                        .filter(r -> !ALLOWED_ROLES.contains(r))
                        .anyMatch(r -> AuthzRegistry.authenticationService()
                                .authenticate(username, password, r)
                                .isPresent());

        if (hasDisallowedRole) {
            eapli.exemplo.tcpserver.logging.UdpLogger.log("LOGIN_FAIL", username, request.clientIp(), request.clientPort(), "UNKNOWN");
            return TcpResponse.unauthorized();
        }

        eapli.exemplo.tcpserver.logging.UdpLogger.log("LOGIN_FAIL", username, request.clientIp(), request.clientPort(), "UNKNOWN");
        return TcpResponse.error("Invalid credentials");
    }
}
