package eapli.exemplo.tcpclient.connection;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import eapli.exemplo.tcpserver.protocol.TcpRequest;
import eapli.exemplo.tcpserver.protocol.TcpResponse;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Encapsulates the raw TCP connection to the server.
 *
 * <p>Handles a single connection lifecycle: connect → send/receive loop →
 * disconnect. This class is intentionally role-agnostic so that it can be
 * reused by the Air Transport Company Collaborator client (US78), the Weather
 * Person client (US44), and the Pilot client (US86) without modification.</p>
 *
 * <h3>Wire protocol</h3>
 * <pre>
 *   Client → Server : one JSON line per request  (TcpRequest serialised)
 *   Server → Client : one JSON line per response (TcpResponse serialised)
 * </pre>
 *
 * <h3>Lifecycle</h3>
 * <pre>{@code
 *   TcpClientConnection conn = new TcpClientConnection();
 *   conn.connect("localhost", 9999);
 *   TcpResponse resp = conn.send(request);
 *   conn.disconnect();
 * }</pre>
 */
public class TcpClientConnection {

    private static final Logger LOGGER = Logger.getLogger(TcpClientConnection.class.getName());
    private static final ObjectMapper MAPPER = new ObjectMapper();

    private Socket socket;
    private PrintWriter writer;
    private BufferedReader reader;

    /**
     * Opens a TCP connection to the given host and port.
     *
     * @param host server hostname or IP address
     * @param port server port (1–65535)
     * @throws IOException if the connection cannot be established
     */
    public void connect(final String host, final int port) throws IOException {
        if (isConnected()) {
            throw new IllegalStateException("Already connected. Call disconnect() first.");
        }
        socket = new Socket(host, port);
        writer = new PrintWriter(socket.getOutputStream(), true);
        reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        LOGGER.info("Connected to TCP server at " + host + ":" + port);
    }

    /**
     * Returns {@code true} if the connection is currently open.
     */
    public boolean isConnected() {
        return socket != null && socket.isConnected() && !socket.isClosed();
    }

    /**
     * Sends a {@link TcpRequest} and blocks until the server sends back a
     * {@link TcpResponse}.
     *
     * @param request the request to send (must not be {@code null})
     * @return the server's response
     * @throws IOException if an I/O error occurs or the connection was closed
     * @throws IllegalStateException if not connected
     */
    public TcpResponse send(final TcpRequest request) throws IOException {
        ensureConnected();

        // Serialise the request to a single JSON line
        final String json = MAPPER.writeValueAsString(buildMap(request));
        writer.println(json);

        // Block until the server replies
        final String line = reader.readLine();
        if (line == null) {
            throw new IOException("Server closed the connection unexpectedly");
        }

        return parseResponse(line.trim());
    }

    /**
     * Closes the connection gracefully. Safe to call even if not connected.
     */
    public void disconnect() {
        if (socket == null) {
            return;
        }
        try {
            socket.close();
        } catch (final IOException e) {
            LOGGER.log(Level.FINE, "Error closing socket", e);
        } finally {
            socket = null;
            writer = null;
            reader = null;
        }
        LOGGER.info("Disconnected from TCP server.");
    }

    // ─── private helpers ──────────────────────────────────────────────────────

    private void ensureConnected() {
        if (!isConnected()) {
            throw new IllegalStateException("Not connected. Call connect() first.");
        }
    }

    /**
     * Builds a plain map from the {@link TcpRequest} so Jackson serialises the
     * three fields in the exact order the server expects.
     */
    private java.util.Map<String, Object> buildMap(final TcpRequest request) {
        final java.util.LinkedHashMap<String, Object> map = new java.util.LinkedHashMap<>();
        map.put("action", request.action());
        map.put("token",  request.token());
        map.put("data",   request.data());
        return map;
    }

    private TcpResponse parseResponse(final String json) throws IOException {
        final JsonNode node = MAPPER.readTree(json);
        final String status  = node.path("status").asText(null);
        final String message = node.path("message").asText(null);
        final JsonNode data  = node.has("data") ? node.get("data") : null;

        return switch (status) {
            case "OK"           -> TcpResponse.ok(message, data);
            case "ERROR"        -> TcpResponse.error(message);
            case "UNAUTHORIZED" -> TcpResponse.unauthorized();
            default             -> TcpResponse.error("Unknown status from server: " + status);
        };
    }
}
