package eapli.exemplo.app.logging;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Collectors;

public class SharedLogState {

    private static SharedLogState instance;

    // Use concurrent collections to guarantee Thread-Safety between UDP writing and HTTP reading
    private final CopyOnWriteArrayList<LogEntry> logs;
    private final ConcurrentHashMap<String, ActiveUser> activeUsers;

    private SharedLogState() {
        this.logs = new CopyOnWriteArrayList<>();
        this.activeUsers = new ConcurrentHashMap<>();
    }

    public static synchronized SharedLogState getInstance() {
        if (instance == null) {
            instance = new SharedLogState();
        }
        return instance;
    }

    public void addLog(LogEntry log) {
        if (log != null) {
            logs.add(log);
            updateActiveUserState(log);
        }
    }

    private void updateActiveUserState(LogEntry log) {
        if ("LOGIN_SUCCESS".equalsIgnoreCase(log.getAction())) {
            activeUsers.put(log.getUsername(), new ActiveUser(
                    log.getUsername(),
                    log.getIpAddress(),
                    log.getPort(),
                    log.getService(),
                    log.getTimestamp()
            ));
        } else if ("LOGOUT".equalsIgnoreCase(log.getAction()) || "DISCONNECT".equalsIgnoreCase(log.getAction())) {
            activeUsers.remove(log.getUsername());
        }
    }

    public List<LogEntry> getLogs() {
        return new ArrayList<>(logs);
    }

    public List<ActiveUser> getActiveUsers() {
        return new ArrayList<>(activeUsers.values());
    }
    
    public String getLogsAsJson() {
        String entries = logs.stream()
                .map(LogEntry::toJson)
                .collect(Collectors.joining(","));
        return "[" + entries + "]";
    }

    public String getActiveUsersAsJson() {
        String entries = activeUsers.values().stream()
                .map(ActiveUser::toJson)
                .collect(Collectors.joining(","));
        return "[" + entries + "]";
    }

    // For testing purposes
    protected void clear() {
        logs.clear();
        activeUsers.clear();
    }
}
