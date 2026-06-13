package eapli.exemplo.tcpserver.server;

import eapli.exemplo.tcpserver.protocol.TcpRequest;
import eapli.exemplo.tcpserver.protocol.TcpResponse;
import eapli.exemplo.tcpserver.session.SessionManager;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Handles a single connected TCP client for its entire lifetime.
 *
 * <p>Reads newline-delimited JSON from the socket's input stream, dispatches
 * each message through {@link MessageDispatcher}, and writes the JSON
 * response back. The loop ends when:
 * <ul>
 *   <li>the client closes the connection (EOF on the stream), or</li>
 *   <li>the client sends a request with {@code action = "LOGOUT"}.</li>
 * </ul>
 * </p>
 *
 * <p>An instance of this class is created per connection and run on its own
 * thread by {@link TcpServer}.</p>
 */
public class ClientSession implements Runnable {

    private static final Logger LOGGER = Logger.getLogger(ClientSession.class.getName());

    private final Socket socket;
    private final MessageDispatcher dispatcher;

    /**
     * @param socket     the accepted client socket (not {@code null})
     * @param dispatcher the message dispatcher shared across the session
     */
    public ClientSession(final Socket socket, final MessageDispatcher dispatcher) {
        this.socket = socket;
        this.dispatcher = dispatcher;
    }

    @Override
    public void run() {
        final String clientAddress = socket.getRemoteSocketAddress().toString();
        LOGGER.info("TCP client connected: " + clientAddress);

        String clientIp = "UNKNOWN";
        int clientPort = -1;
        if (socket.getRemoteSocketAddress() instanceof java.net.InetSocketAddress) {
            java.net.InetSocketAddress addr = (java.net.InetSocketAddress) socket.getRemoteSocketAddress();
            clientIp = addr.getAddress().getHostAddress();
            clientPort = addr.getPort();
        }

        String lastToken = null;

        try (
                final BufferedReader reader = new BufferedReader(
                        new InputStreamReader(socket.getInputStream()));
                final PrintWriter writer = new PrintWriter(socket.getOutputStream(), true)
        ) {
            String line;
            while ((line = reader.readLine()) != null) {
                final String trimmed = line.trim();
                if (trimmed.isEmpty()) {
                    continue;
                }

                TcpResponse response;
                boolean shouldDisconnect = false;

                try {
                    TcpRequest request = TcpRequest.fromJson(trimmed).withClientInfo(clientIp, clientPort);
                    if (request.token() != null && !request.token().isEmpty()) {
                        lastToken = request.token();
                    }
                    response = dispatcher.dispatch(request);

                    // Capture the newly generated token if this was a successful login
                    if ("LOGIN".equalsIgnoreCase(request.action()) && "OK".equals(response.status()) && response.data() != null && response.data().has("token")) {
                        lastToken = response.data().get("token").asText();
                    }

                    // Signal the loop to terminate after the response is flushed
                    if ("LOGOUT".equalsIgnoreCase(request.action())) {
                        shouldDisconnect = true;
                    }
                } catch (final IllegalArgumentException e) {
                    LOGGER.log(Level.WARNING, "Malformed JSON from " + clientAddress + ": " + e.getMessage());
                    response = TcpResponse.error("Malformed JSON: " + e.getMessage());
                }

                writer.println(response.toJson());

                if (shouldDisconnect) {
                    LOGGER.info("Client " + clientAddress + " logged out — closing session.");
                    break;
                }
            }
        } catch (final Exception e) {
            LOGGER.log(Level.WARNING, "Error handling client " + clientAddress, e);
        } finally {
            closeQuietly();
            LOGGER.info("TCP client disconnected: " + clientAddress);

            String username = "UNKNOWN";
            String service = "UNKNOWN";
            if (lastToken != null) {
                java.util.Optional<SessionManager.Session> optSession = SessionManager.getInstance().validate(lastToken);
                if (optSession.isPresent()) {
                    username = optSession.get().username();
                    service = eapli.exemplo.tcpserver.logging.UdpLogger.mapRoleToService(optSession.get().role());
                }
            }
            eapli.exemplo.tcpserver.logging.UdpLogger.log("DISCONNECT", username, clientIp, clientPort, service);
        }
    }

    private void closeQuietly() {
        try {
            socket.close();
        } catch (final Exception e) {
            LOGGER.log(Level.FINE, "Error closing client socket", e);
        }
    }
}
