package eapli.exemplo.tcpserver.handlers;

import eapli.exemplo.tcpserver.protocol.TcpRequest;
import eapli.exemplo.tcpserver.protocol.TcpResponse;
import eapli.exemplo.tcpserver.session.SessionManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link InsertWeatherDataHandler} (US082 – TCP handler layer).
 *
 * <p>These tests exercise the handler's authentication/authorisation and input
 * validation responsibilities. They do NOT test the full business flow (weather
 * application) because that requires a running database and is covered at the
 * controller and domain layers.
 */
class InsertWeatherDataHandlerTest {

    private InsertWeatherDataHandler handler;

    @BeforeEach
    void setUp() {
        handler = new InsertWeatherDataHandler();
    }

    private String seedSession(final String username, final String role) {
        return SessionManager.getInstance().createSession(username, role);
    }

    // -----------------------------------------------------------------------
    // AC1 – Authorization
    // -----------------------------------------------------------------------

    /**
     * A user with a non-PILOT role must receive UNAUTHORIZED.
     */
    @Test
    void ensureUnauthorizedWhenWrongRole() {
        // Arrange
        String token = seedSession("user", "ATCC");
        TcpRequest request = TcpRequest.fromJson(
                "{\"action\":\"INSERT_WEATHER\",\"token\":\"" + token
                        + "\",\"data\":{\"weatherData\":\"TAP1234\"}}");

        // Act
        TcpResponse response = handler.handle(request);

        // Assert
        assertEquals("UNAUTHORIZED", response.status());
    }

    /**
     * A request without a valid session token must receive UNAUTHORIZED.
     */
    @Test
    void ensureUnauthorizedWhenTokenInvalid() {
        // Arrange
        TcpRequest request = TcpRequest.fromJson(
                "{\"action\":\"INSERT_WEATHER\",\"token\":\"invalid-token\","
                        + "\"data\":{\"weatherData\":\"TAP1234\"}}");

        // Act
        TcpResponse response = handler.handle(request);

        // Assert
        assertEquals("UNAUTHORIZED", response.status());
    }

    // -----------------------------------------------------------------------
    // AC3 – Input validation
    // -----------------------------------------------------------------------

    /**
     * A PILOT request missing the weatherData field must receive ERROR.
     */
    @Test
    void ensureErrorWhenMissingData() {
        // Arrange
        String token = seedSession("pilot", "PILOT");
        TcpRequest request = TcpRequest.fromJson(
                "{\"action\":\"INSERT_WEATHER\",\"token\":\"" + token + "\",\"data\":{}}");

        // Act
        TcpResponse response = handler.handle(request);

        // Assert
        assertEquals("ERROR", response.status());
        assertEquals("Missing weather data.", response.message());
    }

    /**
     * A valid PILOT request for a non-existent flight plan designator must receive
     * an ERROR (the handler tries to look up the plan and can't find it).
     * This confirms the handler no longer returns a stub OK.
     */
    @Test
    void ensureErrorWhenFlightPlanNotFound() {
        // Arrange – "NONEXISTENT" is not in the repository
        String token = seedSession("pilot", "PILOT");
        TcpRequest request = TcpRequest.fromJson(
                "{\"action\":\"INSERT_WEATHER\",\"token\":\"" + token
                        + "\",\"data\":{\"weatherData\":\"NONEXISTENT\"}}");

        // Act
        TcpResponse response = handler.handle(request);

        // Assert – handler returns ERROR because the plan does not exist
        // (this also verifies the handler is no longer a stub that returns OK blindly)
        assertEquals("ERROR", response.status());
        assertTrue(response.message().toLowerCase().contains("not found")
                        || response.message().toLowerCase().contains("failed")
                        || response.message().toLowerCase().contains("no eligible"),
                "Error message should mention that the plan could not be found: " + response.message());
    }
}
