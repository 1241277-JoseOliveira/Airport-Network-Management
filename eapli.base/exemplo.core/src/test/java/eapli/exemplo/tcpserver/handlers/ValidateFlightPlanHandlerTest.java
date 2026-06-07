package eapli.exemplo.tcpserver.handlers;

import eapli.exemplo.tcpserver.protocol.TcpRequest;
import eapli.exemplo.tcpserver.protocol.TcpResponse;
import eapli.exemplo.tcpserver.session.SessionManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ValidateFlightPlanHandlerTest {

    private ValidateFlightPlanHandler handler;

    @BeforeEach
    void setUp() {
        handler = new ValidateFlightPlanHandler();
    }

    private String seedSession(final String username, final String role) {
        return SessionManager.getInstance().createSession(username, role);
    }

    @Test
    void ensureUnauthorizedWhenWrongRole() {
        String token = seedSession("user", "ATCC");
        TcpRequest request = TcpRequest.fromJson("{\"action\":\"VALIDATE_FLIGHT_PLAN\",\"token\":\"" + token + "\",\"data\":{\"flightPlanId\":\"id\"}}");
        TcpResponse response = handler.handle(request);
        assertEquals("UNAUTHORIZED", response.status());
    }

    @Test
    void ensureErrorWhenMissingData() {
        String token = seedSession("pilot", "PILOT");
        TcpRequest request = TcpRequest.fromJson("{\"action\":\"VALIDATE_FLIGHT_PLAN\",\"token\":\"" + token + "\",\"data\":{}}");
        TcpResponse response = handler.handle(request);
        assertEquals("ERROR", response.status());
        assertEquals("Missing flight plan ID.", response.message());
    }

    @Test
    void ensureSuccessWithValidData() {
        String token = seedSession("pilot", "PILOT");
        TcpRequest request = TcpRequest.fromJson("{\"action\":\"VALIDATE_FLIGHT_PLAN\",\"token\":\"" + token + "\",\"data\":{\"flightPlanId\":\"id\"}}");
        TcpResponse response = handler.handle(request);
        assertEquals("OK", response.status());
    }
}
