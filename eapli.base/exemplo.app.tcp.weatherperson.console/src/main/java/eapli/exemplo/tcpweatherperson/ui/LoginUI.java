package eapli.exemplo.tcpweatherperson.ui;

import eapli.exemplo.tcpweatherperson.session.TcpClientSession;
import eapli.exemplo.tcpserver.protocol.TcpRequest;
import eapli.exemplo.tcpserver.protocol.TcpResponse;

import java.io.Console;
import java.io.IOException;
import java.util.Scanner;

/**
 * Console UI that asks the Weather_Person for credentials and performs a TCP LOGIN.
 *
 * <p>On success, verifies the authenticated user holds the <b>WEATHERPERSON</b> role.
 * If not, the session is immediately invalidated and login is rejected.</p>
 *
 * <h3>Expected server request format</h3>
 * <pre>
 * {"action":"LOGIN","token":null,"data":{"username":"alice","password":"secret"}}
 * </pre>
 *
 * <h3>Expected server response format (success)</h3>
 * <pre>
 * {"status":"OK","message":"Login successful. Welcome, alice!","data":{"token":"uuid","role":"WEATHERPERSON"}}
 * </pre>
 */
public class LoginUI {

    private static final String SEPARATOR = "=============================================";

    private final TcpClientSession session;
    private final Scanner scanner;

    public LoginUI(final TcpClientSession session) {
        this.session = session;
        this.scanner = new Scanner(System.in);
    }

    public boolean show() {
        System.out.println(SEPARATOR);
        System.out.println("  Weather Person - Remote Access");
        System.out.println(SEPARATOR);
        System.out.print("Username: ");
        final String username = scanner.nextLine().trim();

        final String password = readPassword();

        if (username.isBlank() || password.isBlank()) {
            System.out.println("[ERROR] Username and password cannot be empty.");
            return false;
        }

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

        return handleResponse(response);
    }

    private boolean handleResponse(final TcpResponse response) {
        switch (response.status()) {
            case "OK" -> {
                if (response.data() == null || !response.data().has("token")) {
                    System.out.println("[ERROR] Server returned OK but no token was provided.");
                    return false;
                }

                final String token = response.data().get("token").asText();
                final String role  = response.data().has("role") ? response.data().get("role").asText() : "";

                if (!"WEATHER_PERSON".equals(role)) {
                    System.out.println("[ACCESS DENIED] This console is exclusive for Weather Persons. Your role: " + role);
                    // Invalidate the token immediately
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
        System.out.print("Password: ");
        return scanner.nextLine().trim();
    }

    private static String escape(final String value) {
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
