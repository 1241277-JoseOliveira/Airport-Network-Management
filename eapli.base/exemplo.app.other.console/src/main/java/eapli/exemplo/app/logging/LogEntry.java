package eapli.exemplo.app.logging;

import java.util.Objects;

public class LogEntry {
    private final String action; // LOGIN or LOGOUT
    private final String timestamp;
    private final String username;
    private final String ipAddress;
    private final int port;
    private final String service; // US44, US78, US86

    public LogEntry(String action, String timestamp, String username, String ipAddress, int port, String service) {
        this.action = action;
        this.timestamp = timestamp;
        this.username = username;
        this.ipAddress = ipAddress;
        this.port = port;
        this.service = service;
    }

    public String getAction() { return action; }
    public String getTimestamp() { return timestamp; }
    public String getUsername() { return username; }
    public String getIpAddress() { return ipAddress; }
    public int getPort() { return port; }
    public String getService() { return service; }

    public String toJson() {
        return String.format("{\"action\":\"%s\",\"timestamp\":\"%s\",\"username\":\"%s\",\"ipAddress\":\"%s\",\"port\":%d,\"service\":\"%s\"}",
                escape(action), escape(timestamp), escape(username), escape(ipAddress), port, escape(service));
    }

    private String escape(String value) {
        if (value == null) return "";
        return value.replace("\"", "\\\"");
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        LogEntry logEntry = (LogEntry) o;
        return port == logEntry.port && Objects.equals(action, logEntry.action) && Objects.equals(timestamp, logEntry.timestamp) && Objects.equals(username, logEntry.username) && Objects.equals(ipAddress, logEntry.ipAddress) && Objects.equals(service, logEntry.service);
    }

    @Override
    public int hashCode() {
        return Objects.hash(action, timestamp, username, ipAddress, port, service);
    }
}
