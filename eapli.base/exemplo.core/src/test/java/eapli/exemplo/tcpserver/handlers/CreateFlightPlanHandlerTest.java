package eapli.exemplo.tcpserver.handlers;

import eapli.exemplo.tcpserver.protocol.TcpRequest;
import eapli.exemplo.tcpserver.protocol.TcpResponse;
import eapli.exemplo.tcpserver.session.SessionManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CreateFlightPlanHandlerTest {

    private CreateFlightPlanHandler handler;

    @BeforeEach
    void setUp() {
        handler = new CreateFlightPlanHandler();
    }

    private String seedSession(final String username, final String role) {
        return SessionManager.getInstance().createSession(username, role);
    }

    @Test
    void ensureUnauthorizedWhenNoToken() {
        TcpRequest request = TcpRequest.fromJson("{\"action\":\"CREATE_FLIGHT_PLAN\",\"data\":{\"details\":\"test\"}}");
        TcpResponse response = handler.handle(request);
        assertEquals("UNAUTHORIZED", response.status());
    }

    @Test
    void ensureUnauthorizedWhenWrongRole() {
        String token = seedSession("user", "ATCC");
        TcpRequest request = TcpRequest.fromJson("{\"action\":\"CREATE_FLIGHT_PLAN\",\"token\":\"" + token + "\",\"data\":{\"details\":\"test\"}}");
        TcpResponse response = handler.handle(request);
        assertEquals("UNAUTHORIZED", response.status());
    }

    @Test
    void ensureErrorWhenMissingData() {
        String token = seedSession("pilot", "PILOT");
        TcpRequest request = TcpRequest.fromJson("{\"action\":\"CREATE_FLIGHT_PLAN\",\"token\":\"" + token + "\",\"data\":{}}");
        TcpResponse response = handler.handle(request);
        assertEquals("ERROR", response.status());
        assertEquals("Missing flight plan details.", response.message());
    }

    @Test
    void ensureSuccessWithValidData() {
        String token = seedSession("pilot", "PILOT");
        TcpRequest request = TcpRequest.fromJson("{\"action\":\"CREATE_FLIGHT_PLAN\",\"token\":\"" + token + "\",\"data\":{\"details\":\"test details\"}}");
        TcpResponse response = handler.handle(request);
        assertEquals("OK", response.status());
    }
}
