package eapli.exemplo.tcpserver.logging;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.logging.Level;
import java.util.logging.Logger;

import eapli.exemplo.AppSettings;

/**
 * Utility class to send UDP logging datagrams for remote accesses.
 */
public final class UdpLogger {

    private static final Logger LOGGER = Logger.getLogger(UdpLogger.class.getName());

    private UdpLogger() {
        // utility class
    }

    /**
     * Maps a role string to its corresponding RCOMP service.
     */
    public static String mapRoleToService(String roleStr) {
        if (roleStr == null) return "UNKNOWN";
        switch (roleStr) {
            case "AIR_TRANSPORT_COMPANY_COLLABORATOR": return "US78";
            case "PILOT": return "US86";
            case "WEATHER_PERSON": return "US44";
            default: return "UNKNOWN";
        }
    }

    /**
     * Logs a remote access event to the UDP logging server.
     *
     * @param eventType  The type of event (LOGIN_SUCCESS, LOGIN_FAIL, LOGOUT, DISCONNECT)
     * @param username   The username of the client (or UNKNOWN)
     * @param clientIp   The IP address of the client
     * @param clientPort The port number of the client
     * @param service    The service being accessed (US44, US78, US86, or UNKNOWN)
     */
    public static void log(final String eventType, final String username, final String clientIp, final int clientPort, final String service) {
        final AppSettings settings = new AppSettings();
        final String host = settings.getUdpLoggingHost();
        final int port = settings.getUdpLoggingPort();

        final String timestamp = LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        final String message = String.format("%s,%s,%s,%d,%s,%s",
                timestamp, username, clientIp, clientPort, service, eventType);

        try (final DatagramSocket socket = new DatagramSocket()) {
            final byte[] buf = message.getBytes();
            final InetAddress address = InetAddress.getByName(host);
            final DatagramPacket packet = new DatagramPacket(buf, buf.length, address, port);
            socket.send(packet);
        } catch (final Exception e) {
            LOGGER.log(Level.WARNING, "Failed to send UDP log message", e);
        }
    }
}
