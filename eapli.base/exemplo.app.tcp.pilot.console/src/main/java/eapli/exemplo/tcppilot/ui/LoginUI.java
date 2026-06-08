package eapli.exemplo.tcppilot.ui;

import eapli.exemplo.tcppilot.session.TcpClientSession;
import eapli.exemplo.tcpserver.protocol.TcpRequest;
import eapli.exemplo.tcpserver.protocol.TcpResponse;

import java.io.Console;
import java.io.IOException;
import java.util.Scanner;

/**
 * Console UI that asks the user for credentials and performs a TCP LOGIN.
 *
 * <p>On success, the server returns a JSON body containing a {@code token}
 * field which is stored in the provided {@link TcpClientSession}. On failure,
 * the error message from the server is printed and the method returns
 * {@code false} so the caller can offer a retry.</p>
 *
 * <h3>Expected server request format</h3>
 * <pre>
 * {"action":"LOGIN","token":null,"data":{"username":"alice","password":"secret"}}
 * </pre>
 *
 * <h3>Expected server response format (success)</h3>
 * <pre>
 * {"status":"OK","message":"Login successful. Welcome, alice!","data":{"token":"uuid"}}
 * </pre>
 */
public class LoginUI {

    private static final String SEPARATOR = "=============================================";

    private final TcpClientSession session;
    private final Scanner scanner;

    /**
     * @param session the session that will receive the token on success
     */
    public LoginUI(final TcpClientSession session) {
        this.session = session;
        this.scanner = new Scanner(System.in);
    }

    /**
     * Shows the login form and attempts authentication.
     *
     * @return {@code true} if login was successful, {@code false} otherwise
     */
    public boolean show() {
        System.out.println(SEPARATOR);
        System.out.println("  Pilot — Remote Access");
        System.out.println(SEPARATOR);
        System.out.print("Username: ");
        final String username = scanner.nextLine().trim();

        // Try to use the system Console for password masking; fall back to plain
        // Scanner if running without a real terminal (e.g. IDE redirect)
        final String password = readPassword();

        if (username.isBlank() || password.isBlank()) {
            System.out.println("[ERROR] Username and password cannot be empty.");
            return false;
        }

        // Build the LOGIN JSON request
        final String loginJson = String.format(
                "{\"action\":\"LOGIN\",\"token\":null,\"data\":{\"username\":\"%s\",\"password\":\"%s\"}}",
                escape(username), escape(password));

        final TcpRequest request = TcpRequest.fromJson(loginJson);

        final TcpResponse response;
        try {
            response = session.connection().send(request);
        } catch (final IOException e) {
            System.out.println("[ERROR] Could not reach the server: " + e.getMessage());
            return false;
        }

        return handleResponse(response, username);
    }

    // ─── private helpers ──────────────────────────────────────────────────────

    private boolean handleResponse(final TcpResponse response, final String username) {
        switch (response.status()) {
            case "OK" -> {
                // Extract the token from the data node
                if (response.data() == null || !response.data().has("token")) {
                    System.out.println("[ERROR] Server returned OK but no token was provided.");
                    return false;
                }
                
                final String token = response.data().get("token").asText();
                final String role = response.data().has("role") ? response.data().get("role").asText() : "";
                
                if (!"PILOT".equals(role)) {
                    System.out.println("[ACCESS DENIED] This console is exclusive for Pilots. Your role: " + role);
                    // Inform server to logout immediately to invalidate the unused token
                    session.setToken(token);
                    session.logout();
                    return false;
                }
                
                session.setToken(token);
                System.out.println("[OK] " + response.message());
                return true;
            }
            case "UNAUTHORIZED" -> {
                System.out.println("[ACCESS DENIED] Your account does not have permission to use this application.");
                return false;
            }
            default -> {
                System.out.println("[ERROR] " + response.message());
                return false;
            }
        }
    }

    private String readPassword() {
        final Console console = System.console();
        if (console != null) {
            final char[] pwd = console.readPassword("Password: ");
            return pwd == null ? "" : new String(pwd);
        }
        // Fallback (IDE / pipe)
        System.out.print("Password: ");
        return scanner.nextLine().trim();
    }

    /** Escapes double-quotes and backslashes for safe embedding in JSON. */
    private static String escape(final String value) {
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
