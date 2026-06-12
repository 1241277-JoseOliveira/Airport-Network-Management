package eapli.exemplo.app.logging;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SharedLogStateTest {

    private SharedLogState state;

    @BeforeEach
    void setUp() {
        state = SharedLogState.getInstance();
        state.clear();
    }

    @Test
    void ensureAddLogStoresLogCorrectly() {
        // Arrange
        LogEntry entry = new LogEntry("LOGIN_SUCCESS", "2026-06-12T10:00:00Z", "user1", "127.0.0.1", 50000, "US86");

        // Act
        state.addLog(entry);

        // Assert
        List<LogEntry> logs = state.getLogs();
        assertEquals(1, logs.size());
        assertEquals(entry, logs.get(0));
    }

    @Test
    void ensureAddLogLoginAddsActiveUser() {
        // Arrange
        LogEntry entry = new LogEntry("LOGIN_SUCCESS", "2026-06-12T10:00:00Z", "user1", "127.0.0.1", 50000, "US86");

        // Act
        state.addLog(entry);

        // Assert
        List<ActiveUser> activeUsers = state.getActiveUsers();
        assertEquals(1, activeUsers.size());
        assertEquals("user1", activeUsers.get(0).getUsername());
        assertEquals("127.0.0.1", activeUsers.get(0).getIpAddress());
        assertEquals(50000, activeUsers.get(0).getPort());
        assertEquals("US86", activeUsers.get(0).getService());
    }

    @Test
    void ensureAddLogLogoutRemovesActiveUser() {
        // Arrange
        LogEntry loginEntry = new LogEntry("LOGIN_SUCCESS", "2026-06-12T10:00:00Z", "user1", "127.0.0.1", 50000, "US86");
        LogEntry logoutEntry = new LogEntry("LOGOUT", "2026-06-12T10:05:00Z", "user1", "127.0.0.1", 50000, "US86");
        state.addLog(loginEntry); // User is active

        // Act
        state.addLog(logoutEntry); // User logs out

        // Assert
        List<ActiveUser> activeUsers = state.getActiveUsers();
        assertEquals(0, activeUsers.size(), "Active users list should be empty after logout");
        
        List<LogEntry> logs = state.getLogs();
        assertEquals(2, logs.size(), "History should contain both LOGIN and LOGOUT logs");
    }

    @Test
    void ensureGetLogsAsJsonReturnsValidString() {
        // Arrange
        LogEntry entry = new LogEntry("LOGIN_SUCCESS", "10:00", "user", "IP", 80, "US44");
        state.addLog(entry);

        // Act
        String json = state.getLogsAsJson();

        // Assert
        assertTrue(json.startsWith("[{"));
        assertTrue(json.endsWith("}]"));
        assertTrue(json.contains("\"username\":\"user\""));
        assertTrue(json.contains("\"service\":\"US44\""));
    }

    @Test
    void ensureGetActiveUsersAsJsonReturnsValidString() {
        // Arrange
        LogEntry entry = new LogEntry("LOGIN_SUCCESS", "10:00", "user", "IP", 80, "US44");
        state.addLog(entry);

        // Act
        String json = state.getActiveUsersAsJson();

        // Assert
        assertTrue(json.startsWith("[{"));
        assertTrue(json.endsWith("}]"));
        assertTrue(json.contains("\"username\":\"user\""));
    }
}
