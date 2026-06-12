package eapli.exemplo.app.logging;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.nio.charset.StandardCharsets;
import java.util.logging.Level;
import java.util.logging.Logger;

public class UdpServerThread extends Thread {

    private static final Logger LOGGER = Logger.getLogger(UdpServerThread.class.getName());
    private final int port;
    private volatile boolean running = true;

    public UdpServerThread(int port) {
        this.port = port;
    }

    @Override
    public void run() {
        LOGGER.log(Level.INFO, "Starting UDP Logging Server on port {0}...", port);

        try (DatagramSocket socket = new DatagramSocket(port)) {
            byte[] buffer = new byte[1024];

            while (running) {
                DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                socket.receive(packet);

                String message = new String(packet.getData(), 0, packet.getLength(), StandardCharsets.UTF_8).trim();
                System.out.println("[UDP-LOG] Received: " + message);

                try {
                    LogEntry entry = parseLog(message);
                    if (entry != null) {
                        SharedLogState.getInstance().addLog(entry);
                    }
                } catch (IllegalArgumentException e) {
                    LOGGER.log(Level.WARNING, "Failed to parse log message: " + message, e);
                }
            }
        } catch (Exception e) {
            if (running) {
                LOGGER.log(Level.SEVERE, "UDP Server encountered an error and stopped", e);
            }
        }
    }

    public void stopServer() {
        running = false;
        // socket will be closed in finally or we would interrupt, but this is a simple implementation
    }

    /**
     * Parses the CSV log message.
     * Expected format: TIMESTAMP,USERNAME,IP,PORT,SERVICE,EVENT_TYPE
     * Example: 2026-06-12T10:00:00Z,user123,192.168.1.100,50000,US86,LOGIN_SUCCESS
     */
    protected LogEntry parseLog(String message) {
        if (message == null || message.isEmpty()) {
            throw new IllegalArgumentException("Message cannot be null or empty");
        }

        String[] parts = message.split(",");
        if (parts.length != 6) {
            throw new IllegalArgumentException("Invalid log format. Expected 6 parts, got " + parts.length);
        }

        String timestamp = parts[0].trim();
        String username = parts[1].trim();
        String ipAddress = parts[2].trim();
        
        int portNum;
        try {
            portNum = Integer.parseInt(parts[3].trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid port number: " + parts[3]);
        }

        String service = parts[4].trim().toUpperCase();
        // Ignore UNKNOWN in validation since UdpLogger sends it for failed logins
        if (!"US44".equals(service) && !"US78".equals(service) && !"US86".equals(service) && !"UNKNOWN".equals(service)) {
            throw new IllegalArgumentException("Invalid service: " + service);
        }
        
        String action = parts[5].trim().toUpperCase();
        if (!action.startsWith("LOGIN") && !action.equals("LOGOUT") && !action.equals("DISCONNECT")) {
            throw new IllegalArgumentException("Invalid action: " + action);
        }

        return new LogEntry(action, timestamp, username, ipAddress, portNum, service);
    }
}
