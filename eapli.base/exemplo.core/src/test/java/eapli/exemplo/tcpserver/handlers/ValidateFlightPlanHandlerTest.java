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
    void ensureErrorWhenDataNotFound() {
        try (org.mockito.MockedStatic<eapli.framework.infrastructure.authz.application.AuthzRegistry> authzStatic = org.mockito.Mockito.mockStatic(eapli.framework.infrastructure.authz.application.AuthzRegistry.class);
             org.mockito.MockedStatic<eapli.exemplo.infrastructure.persistence.PersistenceContext> persistenceStatic = org.mockito.Mockito.mockStatic(eapli.exemplo.infrastructure.persistence.PersistenceContext.class)) {

            eapli.framework.infrastructure.authz.application.AuthorizationService authzMock = org.mockito.Mockito.mock(eapli.framework.infrastructure.authz.application.AuthorizationService.class);
            authzStatic.when(eapli.framework.infrastructure.authz.application.AuthzRegistry::authorizationService).thenReturn(authzMock);

            eapli.exemplo.infrastructure.persistence.RepositoryFactory repoFactoryMock = org.mockito.Mockito.mock(eapli.exemplo.infrastructure.persistence.RepositoryFactory.class);
            eapli.exemplo.flightplanmanagement.repositories.FlightPlanRepository flightPlanRepoMock = org.mockito.Mockito.mock(eapli.exemplo.flightplanmanagement.repositories.FlightPlanRepository.class);
            persistenceStatic.when(eapli.exemplo.infrastructure.persistence.PersistenceContext::repositories).thenReturn(repoFactoryMock);
            org.mockito.Mockito.when(repoFactoryMock.flightPlans()).thenReturn(flightPlanRepoMock);

            org.mockito.Mockito.when(flightPlanRepoMock.findAll()).thenReturn(java.util.Collections.emptyList());

            String token = seedSession("pilot", "PILOT");
            TcpRequest request = TcpRequest.fromJson("{\"action\":\"VALIDATE_FLIGHT_PLAN\",\"token\":\"" + token + "\",\"data\":{\"flightPlanId\":\"id\"}}");
            TcpResponse response = handler.handle(request);
            assertEquals("ERROR", response.status());
            assertEquals("Flight plan not found or not in DRAFT status: id", response.message());
        }
    }
}
