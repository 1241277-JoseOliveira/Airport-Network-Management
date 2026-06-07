package eapli.exemplo.tcpclient.app;

import eapli.exemplo.Application;
import eapli.exemplo.tcpclient.connection.TcpClientConnection;
import eapli.exemplo.tcpclient.session.TcpClientSession;
import eapli.exemplo.tcpclient.ui.AtccMainMenuUI;
import eapli.exemplo.tcpclient.ui.LoginUI;

import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Entry point for the Air Transport Company Collaborator remote client.
 *
 * <p>Reads the server host and port from {@code application.properties}
 * ({@code tcp.server.host} / {@code tcp.server.port}), connects to the
 * TCP server, and runs the login → main-menu → logout cycle.</p>
 *
 * <h3>Execution flow</h3>
 * <ol>
 *   <li>Connect to TCP server.</li>
 *   <li>Show {@link LoginUI}. If login fails, offer retry (up to 3 attempts).</li>
 *   <li>On success, show {@link AtccMainMenuUI} until logout.</li>
 *   <li>After logout, close connection and exit.</li>
 * </ol>
 */
public final class AirTransportCompanyApp {

    private static final Logger LOGGER = Logger.getLogger(AirTransportCompanyApp.class.getName());
    private static final String SEPARATOR = "=============================================";
    private static final int MAX_LOGIN_ATTEMPTS = 3;

    private static final String DEFAULT_HOST = "localhost";
    private static final int    DEFAULT_PORT  = 9999;

    private AirTransportCompanyApp() {
        // utility class — no instantiation
    }

    /**
     * Application entry point.
     *
     * @param args command-line arguments (not used)
     */
    public static void main(final String[] args) {
        printBanner();

        final String host = resolveHost();
        final int    port = resolvePort();

        final TcpClientConnection connection = new TcpClientConnection();

        // Attempt to connect; fatal if the server is unreachable
        try {
            connection.connect(host, port);
        } catch (final IOException e) {
            System.out.println("[FATAL] Cannot connect to server at " + host + ":" + port);
            System.out.println("        " + e.getMessage());
            System.out.println("        Make sure the backoffice application is running.");
            System.exit(1);
        }

        System.out.println("[INFO] Connected to " + host + ":" + port);

        final TcpClientSession session = new TcpClientSession(connection);
        final LoginUI loginUI         = new LoginUI(session);
        final AtccMainMenuUI mainMenu = new AtccMainMenuUI(session);

        // Login → main menu → logout loop
        int attempts = 0;
        boolean authenticated = false;

        while (!authenticated && attempts < MAX_LOGIN_ATTEMPTS) {
            attempts++;
            if (attempts > 1) {
                System.out.println("\nLogin attempt " + attempts + " of " + MAX_LOGIN_ATTEMPTS + ".");
            }
            authenticated = loginUI.show();
        }

        if (authenticated) {
            mainMenu.mainLoop();
        } else {
            System.out.println("\nMaximum login attempts reached. Disconnecting.");
            connection.disconnect();
        }

        System.out.println("\n" + SEPARATOR);
        System.out.println("  Goodbye!");
        System.out.println(SEPARATOR);
        System.exit(0);
    }

    // ─── private helpers ──────────────────────────────────────────────────────

    private static void printBanner() {
        System.out.println(SEPARATOR);
        System.out.println("  Air Transport Company — Remote Console");
        System.out.println("  Version " + Application.VERSION);
        System.out.println("  " + Application.COPYRIGHT);
        System.out.println(SEPARATOR);
    }

    private static String resolveHost() {
        try {
            final String host = Application.settings().getProperty("tcp.server.host");
            return (host != null && !host.isBlank()) ? host.trim() : DEFAULT_HOST;
        } catch (final Exception e) {
            LOGGER.log(Level.WARNING, "Could not read tcp.server.host — using default", e);
            return DEFAULT_HOST;
        }
    }

    private static int resolvePort() {
        try {
            final String raw = Application.settings().getProperty("tcp.server.port");
            if (raw != null && !raw.isBlank()) {
                return Integer.parseInt(raw.trim());
            }
        } catch (final Exception e) {
            LOGGER.log(Level.WARNING, "Could not read tcp.server.port — using default", e);
        }
        return DEFAULT_PORT;
    }
}
