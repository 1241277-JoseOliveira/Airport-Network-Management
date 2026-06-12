package eapli.exemplo.app.logging;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.logging.Level;
import java.util.logging.Logger;

public class HttpServerThread extends Thread {

    private static final Logger LOGGER = Logger.getLogger(HttpServerThread.class.getName());
    private final int port;
    private volatile boolean running = true;

    public HttpServerThread(int port) {
        this.port = port;
    }

    @Override
    public void run() {
        LOGGER.log(Level.INFO, "Starting HTTP Server on port {0}...", port);

        try (ServerSocket serverSocket = new ServerSocket(port)) {
            while (running) {
                Socket clientSocket = serverSocket.accept();
                // Spawn a new worker thread for each HTTP request
                new HttpWorkerThread(clientSocket).start();
            }
        } catch (IOException e) {
            if (running) {
                LOGGER.log(Level.SEVERE, "HTTP Server encountered an error and stopped", e);
            }
        }
    }

    public void stopServer() {
        running = false;
    }
}
