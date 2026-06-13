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
        
        eapli.exemplo.flightplanmanagement.application.CreateFlightPlanController mockController = 
            org.mockito.Mockito.mock(eapli.exemplo.flightplanmanagement.application.CreateFlightPlanController.class);
            
        eapli.exemplo.flightplanmanagement.domain.FlightPlan mockFp = org.mockito.Mockito.mock(eapli.exemplo.flightplanmanagement.domain.FlightPlan.class);
        org.mockito.Mockito.when(mockFp.flightDesignator()).thenReturn(new eapli.exemplo.flightplanmanagement.domain.FlightDesignator("TP123"));
        org.mockito.Mockito.when(mockController.build()).thenReturn(mockFp);
        
        handler = new CreateFlightPlanHandler(mockController);

        String validJson = "{\"action\":\"CREATE_FLIGHT_PLAN\",\"token\":\"" + token + "\",\"data\":{"
                + "\"flightDesignator\":\"TP123\","
                + "\"flightType\":\"SCHEDULED\","
                + "\"routeDesignator\":\"RT123\","
                + "\"globalDepartureAirport\":\"LIS\","
                + "\"globalDepartureDate\":\"13/06/2026\","
                + "\"globalDepartureTime\":\"10:00\","
                + "\"globalArrivalAirport\":\"OPO\","
                + "\"globalArrivalDate\":\"13/06/2026\","
                + "\"globalArrivalTime\":\"11:00\""
                + "}}";
                
        TcpRequest request = TcpRequest.fromJson(validJson);
        TcpResponse response = handler.handle(request);
        assertEquals("OK", response.status());
    }
}
