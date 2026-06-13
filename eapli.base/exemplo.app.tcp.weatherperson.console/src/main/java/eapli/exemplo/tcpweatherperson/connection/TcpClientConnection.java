package eapli.exemplo.tcpweatherperson.connection;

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
 * Encapsulates the raw TCP connection to the server for the Weather Person client (US44).
 *
 * <h3>Wire protocol</h3>
 * <pre>
 *   Client → Server : one JSON line per request  (TcpRequest serialised)
 *   Server → Client : one JSON line per response (TcpResponse serialised)
 * </pre>
 */
public class TcpClientConnection {

    private static final Logger LOGGER = Logger.getLogger(TcpClientConnection.class.getName());
    private static final ObjectMapper MAPPER = new ObjectMapper();

    private Socket socket;
    private PrintWriter writer;
    private BufferedReader reader;

    public void connect(final String host, final int port) throws IOException {
        if (isConnected()) {
            throw new IllegalStateException("Already connected. Call disconnect() first.");
        }
        socket = new Socket(host, port);
        writer = new PrintWriter(socket.getOutputStream(), true);
        reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        LOGGER.info("Connected to TCP server at " + host + ":" + port);
    }

    public boolean isConnected() {
        return socket != null && socket.isConnected() && !socket.isClosed();
    }

    public TcpResponse send(final TcpRequest request) throws IOException {
        ensureConnected();

        final String json = MAPPER.writeValueAsString(buildMap(request));
        writer.println(json);

        final String line = reader.readLine();
        if (line == null) {
            throw new IOException("Server closed the connection unexpectedly");
        }

        return parseResponse(line.trim());
    }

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

    private void ensureConnected() {
        if (!isConnected()) {
            throw new IllegalStateException("Not connected. Call connect() first.");
        }
    }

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
