package eapli.exemplo.app.logging;

import java.io.*;
import java.net.Socket;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.logging.Level;
import java.util.logging.Logger;

public class HttpWorkerThread extends Thread {

    private static final Logger LOGGER = Logger.getLogger(HttpWorkerThread.class.getName());
    private static final String WWW_ROOT = "www";
    private final Socket socket;

    public HttpWorkerThread(Socket socket) {
        this.socket = socket;
    }

    @Override
    public void run() {
        try (
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            OutputStream out = socket.getOutputStream()
        ) {
            String requestLine = in.readLine();
            if (requestLine == null || requestLine.isEmpty()) {
                return;
            }

            String[] parts = requestLine.split(" ");
            if (parts.length < 2 || !"GET".equalsIgnoreCase(parts[0])) {
                sendError(out, 405, "Method Not Allowed");
                return;
            }

            String path = parts[1];
            
            // API Routing
            if ("/api/logs".equals(path)) {
                sendJsonResponse(out, SharedLogState.getInstance().getLogsAsJson());
                return;
            } else if ("/api/active-users".equals(path)) {
                sendJsonResponse(out, SharedLogState.getInstance().getActiveUsersAsJson());
                return;
            }

            // Static Files Routing
            if ("/".equals(path)) {
                path = "/index.html";
            }
            
            serveStaticFile(out, path);

        } catch (IOException e) {
            LOGGER.log(Level.WARNING, "Error handling HTTP request", e);
        } finally {
            try {
                socket.close();
            } catch (IOException e) {
                // Ignore
            }
        }
    }

    private void serveStaticFile(OutputStream out, String path) throws IOException {
        // Try multiple possible locations for the www folder depending on IntelliJ's working directory
        String[] possibleRoots = {
            "www", 
            "eapli.base/exemplo.app.other.console/www",
            "exemplo.app.other.console/www"
        };
        
        File file = null;
        String actualRoot = null;
        
        for (String root : possibleRoots) {
            Path testPath = Paths.get(root, path).normalize();
            File testFile = testPath.toFile();
            if (testFile.exists() && testFile.isFile()) {
                file = testFile;
                actualRoot = root;
                break;
            }
        }

        if (file == null) {
            sendError(out, 404, "Not Found");
            return;
        }

        // Basic security check to prevent path traversal
        if (!file.getAbsolutePath().startsWith(Paths.get(actualRoot).toAbsolutePath().toString())) {
            sendError(out, 403, "Forbidden");
            return;
        }

        String contentType = guessContentType(file.getName());
        byte[] fileBytes = Files.readAllBytes(file.toPath());

        PrintWriter writer = new PrintWriter(out, true);
        writer.println("HTTP/1.1 200 OK");
        writer.println("Content-Type: " + contentType);
        writer.println("Content-Length: " + fileBytes.length);
        writer.println("Connection: close");
        writer.println();
        writer.flush();
        
        out.write(fileBytes);
        out.flush();
    }

    private void sendJsonResponse(OutputStream out, String json) {
        PrintWriter writer = new PrintWriter(out, true);
        writer.println("HTTP/1.1 200 OK");
        writer.println("Content-Type: application/json; charset=UTF-8");
        writer.println("Content-Length: " + json.getBytes().length);
        writer.println("Access-Control-Allow-Origin: *");
        writer.println("Connection: close");
        writer.println();
        writer.println(json);
        writer.flush();
    }

    private void sendError(OutputStream out, int statusCode, String message) {
        PrintWriter writer = new PrintWriter(out, true);
        writer.println("HTTP/1.1 " + statusCode + " " + message);
        writer.println("Content-Type: text/plain");
        writer.println("Connection: close");
        writer.println();
        writer.println(statusCode + " " + message);
        writer.flush();
    }

    private String guessContentType(String fileName) {
        if (fileName.endsWith(".html")) return "text/html; charset=UTF-8";
        if (fileName.endsWith(".css")) return "text/css; charset=UTF-8";
        if (fileName.endsWith(".js")) return "application/javascript; charset=UTF-8";
        return "text/plain";
    }
}
