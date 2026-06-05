package eapli.exemplo.flightmanagement.application;

import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class GenerateSimulationReportControllerTest {

    private MockedStatic<AuthzRegistry> mockedAuthzRegistry;
    private AuthorizationService mockAuthzService;

    @BeforeEach
    public void setUp() {
        mockAuthzService = mock(AuthorizationService.class);
        mockedAuthzRegistry = mockStatic(AuthzRegistry.class);
        mockedAuthzRegistry.when(AuthzRegistry::authorizationService).thenReturn(mockAuthzService);
    }

    @AfterEach
    public void tearDown() {
        if (mockedAuthzRegistry != null) {
            mockedAuthzRegistry.close();
        }
    }

    @Test
    public void testControllerInitialization() {
        GenerateSimulationReportController controller = new GenerateSimulationReportController();
        assertNotNull(controller);
    }
}
