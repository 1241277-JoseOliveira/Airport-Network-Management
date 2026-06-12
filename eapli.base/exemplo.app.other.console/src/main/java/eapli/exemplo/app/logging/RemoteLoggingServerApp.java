package eapli.exemplo.app.logging;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.nio.charset.StandardCharsets;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Remote Accesses Logging Server application.
 *
 * <p>Listens on a configured UDP port for logging datagrams from the TCP server.</p>
 */
public final class RemoteLoggingServerApp {

    private static final Logger LOGGER = Logger.getLogger(RemoteLoggingServerApp.class.getName());
    private static final int DEFAULT_PORT = 9998;

    private RemoteLoggingServerApp() {
        // standalone app
    }

    public static void main(final String[] args) {
        int port = DEFAULT_PORT;
        if (args.length > 0) {
            try {
                port = Integer.parseInt(args[0]);
            } catch (NumberFormatException e) {
                LOGGER.log(Level.WARNING, "Invalid port provided, falling back to default {0}", DEFAULT_PORT);
            }
        }

        LOGGER.log(Level.INFO, "Starting Remote Logging Server...");
        
        int udpPort = port;
        int httpPort = 8080;

        UdpServerThread udpThread = new UdpServerThread(udpPort);
        HttpServerThread httpThread = new HttpServerThread(httpPort);

        udpThread.start();
        httpThread.start();

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            LOGGER.log(Level.INFO, "Shutting down servers...");
            udpThread.stopServer();
            httpThread.stopServer();
        }));

        try {
            udpThread.join();
            httpThread.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
