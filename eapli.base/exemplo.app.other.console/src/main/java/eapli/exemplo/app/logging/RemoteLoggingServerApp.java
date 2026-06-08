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

        LOGGER.log(Level.INFO, "Starting Remote Logging Server on UDP port {0}...", port);

        try (DatagramSocket socket = new DatagramSocket(port)) {
            byte[] buffer = new byte[1024];

            while (true) {
                DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                socket.receive(packet);
                
                String message = new String(packet.getData(), 0, packet.getLength(), StandardCharsets.UTF_8);
                System.out.println("[LOG] " + message);
            }
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Server encountered an error and stopped", e);
        }
    }
}
