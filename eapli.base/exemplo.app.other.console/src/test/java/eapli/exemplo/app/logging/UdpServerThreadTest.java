package eapli.exemplo.app.logging;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UdpServerThreadTest {

    private UdpServerThread udpServer;

    @BeforeEach
    void setUp() {
        // Arrange
        udpServer = new UdpServerThread(0); // Port 0 doesn't bind for pure parsing test
    }

    @Test
    void ensureParseLogValidLogin() {
        // Arrange
        String msg = "2026-06-12T10:00:00Z,user123,192.168.1.100,50000,US86,LOGIN_SUCCESS";

        // Act
        LogEntry entry = udpServer.parseLog(msg);

        // Assert
        assertNotNull(entry);
        assertEquals("LOGIN_SUCCESS", entry.getAction());
        assertEquals("2026-06-12T10:00:00Z", entry.getTimestamp());
        assertEquals("user123", entry.getUsername());
        assertEquals("192.168.1.100", entry.getIpAddress());
        assertEquals(50000, entry.getPort());
        assertEquals("US86", entry.getService());
    }

    @Test
    void ensureParseLogValidLogout() {
        // Arrange
        String msg = "time,user,1.1.1.1,8080,US44,LOGOUT";

        // Act
        LogEntry entry = udpServer.parseLog(msg);

        // Assert
        assertEquals("LOGOUT", entry.getAction());
        assertEquals("US44", entry.getService());
    }

    @Test
    void ensureParseLogFailsOnNullMessage() {
        // Arrange, Act, Assert
        assertThrows(IllegalArgumentException.class, () -> udpServer.parseLog(null));
        assertThrows(IllegalArgumentException.class, () -> udpServer.parseLog(""));
    }

    @Test
    void ensureParseLogFailsOnInvalidPartsLength() {
        // Arrange
        String msg = "LOGIN,time,user"; // Only 3 parts

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> udpServer.parseLog(msg));
    }

    @Test
    void ensureParseLogFailsOnInvalidAction() {
        // Arrange
        String msg = "time,user,IP,80,US86,INVALID_ACTION";

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> udpServer.parseLog(msg));
    }

    @Test
    void ensureParseLogFailsOnInvalidPort() {
        // Arrange
        String msg = "time,user,IP,NOT_A_PORT,US86,LOGIN_SUCCESS";

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> udpServer.parseLog(msg));
    }

    @Test
    void ensureParseLogFailsOnInvalidService() {
        // Arrange
        String msg = "time,user,IP,8080,US99,LOGIN_SUCCESS";

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> udpServer.parseLog(msg));
    }
}
