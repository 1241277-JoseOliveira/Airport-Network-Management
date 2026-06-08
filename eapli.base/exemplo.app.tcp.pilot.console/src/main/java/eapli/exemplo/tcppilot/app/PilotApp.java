package eapli.exemplo.tcppilot.app;

import eapli.exemplo.Application;
import eapli.exemplo.tcppilot.connection.TcpClientConnection;
import eapli.exemplo.tcppilot.session.TcpClientSession;
import eapli.exemplo.tcppilot.ui.PilotMainMenuUI;
import eapli.exemplo.tcppilot.ui.LoginUI;

import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Entry point for the Pilot remote client.
 */
public final class PilotApp {

    private static final Logger LOGGER = Logger.getLogger(PilotApp.class.getName());
    private static final String SEPARATOR = "=============================================";
    private static final int MAX_LOGIN_ATTEMPTS = 3;

    private static final String DEFAULT_HOST = "localhost";
    private static final int    DEFAULT_PORT  = 9999;

    private PilotApp() {
        // utility class — no instantiation
    }

    public static void main(final String[] args) {
        printBanner();

        final String host = resolveHost();
        final int    port = resolvePort();

        final TcpClientConnection connection = new TcpClientConnection();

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
        final PilotMainMenuUI mainMenu = new PilotMainMenuUI(session);

        int attempts = 0;
        boolean authenticated = false;

        while (!authenticated && attempts < MAX_LOGIN_ATTEMPTS) {
            attempts++;
            if (attempts > 1) {
                System.out.println("\nLogin attempt " + attempts + " of " + MAX_LOGIN_ATTEMPTS + ".");
            }
            if (!connection.isConnected()) {
                try {
                    connection.connect(host, port);
                } catch (IOException e) {
                    System.out.println("[FATAL] Cannot reconnect to server at " + host + ":" + port);
                    break;
                }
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

    private static void printBanner() {
        System.out.println(SEPARATOR);
        System.out.println("  Pilot — Remote Console");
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
