package eapli.exemplo.reporting.application;

import eapli.exemplo.aircontrolarea.domain.AreaCode;
import eapli.exemplo.usermanagement.domain.AlSafeRoles;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.UserSession;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.time.YearMonth;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class GenerateMonthlyReportControllerTest {

    private AuthorizationService authzMock;
    private ReportStrategy strategyMock;
    private GenerateMonthlyReportController controller;

    @BeforeEach
    public void setUp() {
        authzMock = mock(AuthorizationService.class);
        strategyMock = mock(ReportStrategy.class);

        // Standard controller for mocking specific stuff
        // We override getOperatorAssignedAca to test logic cleanly
        controller = new GenerateMonthlyReportController(authzMock, strategyMock) {
            private AreaCode getOperatorAssignedAca() {
                return new AreaCode("EUR01");
            }
        };
    }

    @Test
    public void ensureOperatorCanGenerateReportForOwnArea() {
        SystemUser opUser = mock(SystemUser.class);
        when(opUser.hasAny(AlSafeRoles.FLIGHT_CONTROL_OPERATOR)).thenReturn(true);
        UserSession session = mock(UserSession.class);
        when(session.authenticatedUser()).thenReturn(opUser);
        when(authzMock.hasSession()).thenReturn(true);
        when(authzMock.session()).thenReturn(Optional.of(session));

        YearMonth ym = YearMonth.of(2026, 6);
        AreaCode aca = new AreaCode("EUR01"); // matches mocked assigned ACA

        when(strategyMock.generateReport(ym, aca)).thenReturn("OPERATOR REPORT");

        String result = controller.generateReport(ym, "EUR01");

        assertEquals("OPERATOR REPORT", result);
        verify(authzMock, times(1)).ensureAuthenticatedUserHasAnyOf(AlSafeRoles.FLIGHT_CONTROL_OPERATOR);
    }

    @Test
    public void ensureOperatorCannotGenerateReportForDifferentArea() {
        SystemUser opUser = mock(SystemUser.class);
        when(opUser.hasAny(AlSafeRoles.FLIGHT_CONTROL_OPERATOR)).thenReturn(true);
        UserSession session = mock(UserSession.class);
        when(session.authenticatedUser()).thenReturn(opUser);
        when(authzMock.hasSession()).thenReturn(true);
        when(authzMock.session()).thenReturn(Optional.of(session));

        YearMonth ym = YearMonth.of(2026, 6);

        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            controller.generateReport(ym, "USA01"); // different from assigned EUR01
        });

        assertTrue(exception.getMessage().contains("Operator is not assigned to the specified Air Control Area."));
    }
}
