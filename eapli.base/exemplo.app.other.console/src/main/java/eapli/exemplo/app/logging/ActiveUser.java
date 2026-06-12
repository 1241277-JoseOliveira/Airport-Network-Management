package eapli.exemplo.app.logging;

import java.util.Objects;

public class ActiveUser {
    private final String username;
    private final String ipAddress;
    private final int port;
    private final String service;
    private final String lastLoginTimestamp;

    public ActiveUser(String username, String ipAddress, int port, String service, String lastLoginTimestamp) {
        this.username = username;
        this.ipAddress = ipAddress;
        this.port = port;
        this.service = service;
        this.lastLoginTimestamp = lastLoginTimestamp;
    }

    public String getUsername() { return username; }
    public String getIpAddress() { return ipAddress; }
    public int getPort() { return port; }
    public String getService() { return service; }
    public String getLastLoginTimestamp() { return lastLoginTimestamp; }

    public String toJson() {
        return String.format("{\"username\":\"%s\",\"ipAddress\":\"%s\",\"port\":%d,\"service\":\"%s\",\"lastLoginTimestamp\":\"%s\"}",
                escape(username), escape(ipAddress), port, escape(service), escape(lastLoginTimestamp));
    }

    private String escape(String value) {
        if (value == null) return "";
        return value.replace("\"", "\\\"");
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ActiveUser that = (ActiveUser) o;
        return port == that.port && Objects.equals(username, that.username) && Objects.equals(ipAddress, that.ipAddress) && Objects.equals(service, that.service) && Objects.equals(lastLoginTimestamp, that.lastLoginTimestamp);
    }

    @Override
    public int hashCode() {
        return Objects.hash(username, ipAddress, port, service, lastLoginTimestamp);
    }
}
