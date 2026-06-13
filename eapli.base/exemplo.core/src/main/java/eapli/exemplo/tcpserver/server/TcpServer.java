package eapli.exemplo.tcpserver.server;

import eapli.exemplo.Application;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Embedded TCP server for the backoffice application.
 *
 * <p>Opens a {@link ServerSocket} on the configured port and accepts one client
 * at a time. Once the current client disconnects (or logs out), the server
 * loops back to {@link ServerSocket#accept()} and waits for the next
 * connection.</p>
 *
 * <p>The server runs on a daemon thread so that it does not prevent JVM
 * shutdown when the main application exits.</p>
 *
 * <h3>Configuration</h3>
 * The port is read from the EAPLI application properties under the key
 * {@code tcp.server.port}. If the property is absent or invalid, the default
 * port {@value #DEFAULT_PORT} is used.
 *
 * <h3>Lifecycle</h3>
 * <pre>{@code
 *   TcpServer server = new TcpServer();
 *   server.start();          // non-blocking — returns immediately
 *   // ...application runs...
 *   server.stop();           // graceful shutdown
 * }</pre>
 */
public class TcpServer implements Runnable {

    private static final Logger LOGGER = Logger.getLogger(TcpServer.class.getName());

    /** Fallback port when {@code tcp.server.port} is not set. */
    public static final int DEFAULT_PORT = 9999;

    private final int port;
    private final AtomicBoolean running = new AtomicBoolean(false);
    private final MessageDispatcher dispatcher = new MessageDispatcher();

    private volatile ServerSocket serverSocket;
    private volatile Thread serverThread;

    /**
     * Creates a {@code TcpServer} reading the port from EAPLI application
     * properties ({@code tcp.server.port}). Falls back to {@value #DEFAULT_PORT}.
     */
    public TcpServer() {
        this(resolvePort());
    }

    /**
     * Creates a {@code TcpServer} bound to the given port.
     *
     * @param port the TCP port to listen on (1–65535)
     */
    public TcpServer(final int port) {
        if (port < 1 || port > 65535) {
            throw new IllegalArgumentException("Invalid TCP port: " + port);
        }
        this.port = port;
    }

    /**
     * Starts the server on a named daemon thread.
     *
     * @throws IllegalStateException if the server is already running
     */
    public void start() {
        if (running.getAndSet(true)) {
            throw new IllegalStateException("TcpServer is already running");
        }
        serverThread = new Thread(this, "tcp-server");
        serverThread.setDaemon(true);
        serverThread.start();
        LOGGER.info("TcpServer started — listening on port " + port);
    }

    /**
     * Requests a graceful shutdown by closing the {@link ServerSocket}, which
     * unblocks the {@link ServerSocket#accept()} call.
     */
    public void stop() {
        running.set(false);
        closeServerSocket();
        LOGGER.info("TcpServer stopped.");
    }

    /** Returns {@code true} if the server is currently running. */
    public boolean isRunning() {
        return running.get();
    }

    @Override
    public void run() {
        try {
            serverSocket = new ServerSocket(port);
            LOGGER.info("TcpServer accepting connections on port " + port);

            while (running.get()) {
                final Socket clientSocket;
                try {
                    clientSocket = serverSocket.accept();
                } catch (final IOException e) {
                    if (!running.get()) {
                        // Server was stopped intentionally — not an error
                        break;
                    }
                    LOGGER.log(Level.WARNING, "Error accepting TCP connection", e);
                    continue;
                }

                // Handle client asynchronously — one thread per client
                final ClientSession session = new ClientSession(clientSocket, dispatcher);
                new Thread(session).start();
            }
        } catch (final IOException e) {
            if (running.get()) {
                LOGGER.log(Level.SEVERE, "Fatal error in TcpServer", e);
            }
        } finally {
            closeServerSocket();
            running.set(false);
        }
    }

    private void closeServerSocket() {
        if (serverSocket != null && !serverSocket.isClosed()) {
            try {
                serverSocket.close();
            } catch (final IOException e) {
                LOGGER.log(Level.FINE, "Error closing server socket", e);
            }
        }
    }

    // ─── Helper ──────────────────────────────────────────────────────────────

    private static int resolvePort() {
        try {
            final String raw = Application
                    .settings()
                    .getProperty("tcp.server.port");
            if (raw == null || raw.isBlank()) {
                return DEFAULT_PORT;
            }
            return Integer.parseInt(raw.trim());
        } catch (final Exception e) {
            LOGGER.warning("Could not read tcp.server.port from properties — using default " + DEFAULT_PORT);
            return DEFAULT_PORT;
        }
    }
}
