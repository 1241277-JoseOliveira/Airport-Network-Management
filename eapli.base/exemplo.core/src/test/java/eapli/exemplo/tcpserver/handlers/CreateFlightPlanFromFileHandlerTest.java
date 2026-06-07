package eapli.exemplo.tcpserver.handlers;

import eapli.exemplo.tcpserver.protocol.TcpRequest;
import eapli.exemplo.tcpserver.protocol.TcpResponse;
import eapli.exemplo.tcpserver.session.SessionManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CreateFlightPlanFromFileHandlerTest {

    private CreateFlightPlanFromFileHandler handler;

    @BeforeEach
    void setUp() {
        handler = new CreateFlightPlanFromFileHandler();
    }

    private String seedSession(final String username, final String role) {
        return SessionManager.getInstance().createSession(username, role);
    }

    @Test
    void ensureUnauthorizedWhenWrongRole() {
        String token = seedSession("user", "ATCC");
        TcpRequest request = TcpRequest.fromJson("{\"action\":\"CREATE_FLIGHT_PLAN_FILE\",\"token\":\"" + token + "\",\"data\":{\"filePath\":\"test.txt\"}}");
        TcpResponse response = handler.handle(request);
        assertEquals("UNAUTHORIZED", response.status());
    }

    @Test
    void ensureErrorWhenMissingData() {
        String token = seedSession("pilot", "PILOT");
        TcpRequest request = TcpRequest.fromJson("{\"action\":\"CREATE_FLIGHT_PLAN_FILE\",\"token\":\"" + token + "\",\"data\":{}}");
        TcpResponse response = handler.handle(request);
        assertEquals("ERROR", response.status());
        assertEquals("Missing file path.", response.message());
    }
}
