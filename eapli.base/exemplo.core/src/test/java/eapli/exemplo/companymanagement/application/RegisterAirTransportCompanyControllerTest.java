package eapli.exemplo.companymanagement.application;

import eapli.exemplo.companymanagement.domain.AirTransportCompany;
import eapli.exemplo.companymanagement.domain.IataCode;
import eapli.exemplo.companymanagement.domain.IcaoCode;
import eapli.exemplo.companymanagement.repositories.AirTransportCompanyRepository;
import eapli.exemplo.usermanagement.domain.AlSafeRoles;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.domain.model.Role;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import eapli.framework.domain.repositories.IntegrityViolationException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RegisterAirTransportCompanyControllerTest {

    // Using a manual stub for AuthorizationService since its a concrete class from the framework
    // and Mockito 5 inline mocking on JDK 21+ might fail without extensive --add-opens flags.
    private static class AuthorizationServiceStub extends AuthorizationService {
        private boolean shouldFail = false;
        private boolean wasCalled = false;

        public void setFail(boolean shouldFail) {
            this.shouldFail = shouldFail;
        }

        public boolean wasCalled() {
            return wasCalled;
        }

        @Override
        public void ensureAuthenticatedUserHasAnyOf(Role... roles) {
            wasCalled = true;
            if (shouldFail) {
                throw new RuntimeException("Unauthorized");
            }
        }
    }

    private AuthorizationServiceStub authz;

    @Mock
    private AirTransportCompanyRepository repo;

    private RegisterAirTransportCompanyController controller;

    @BeforeEach
    void setUp() {
        authz = new AuthorizationServiceStub();
        controller = new RegisterAirTransportCompanyController(authz, repo);
    }

    @Test
    void ensureMustBeAuthorizedToRegisterCompany() {
        authz.setFail(true);

        assertThrows(RuntimeException.class, () -> controller.registerCompany("TAP Air Portugal", "TP", "TAP"));
        verifyNoInteractions(repo);
    }

    @Test
    void ensureValidCompanyIsRegistered() {
        final AirTransportCompany expected = new AirTransportCompany(new IataCode("TP"), new IcaoCode("TAP"), "TAP Air Portugal");
        when(repo.save(any(AirTransportCompany.class))).thenReturn(expected);

        final AirTransportCompany result = controller.registerCompany("TAP Air Portugal", "TP", "TAP");

        assertTrue(authz.wasCalled());
        verify(repo, times(1)).save(any(AirTransportCompany.class));
        
        assertNotNull(result);
        assertEquals(new IataCode("TP"), result.identity());
        assertEquals(new IcaoCode("TAP"), result.icaoCode());
        assertEquals("TAP Air Portugal", result.designation());
    }

    @Test
    void ensureCannotRegisterCompanyWithInvalidData() {
        assertThrows(IllegalArgumentException.class, () -> controller.registerCompany("TAP Air Portugal", "INVALID_IATA", "TAP"));
        verifyNoInteractions(repo);
    }

    @Test
    void ensureDuplicateIataCodeThrowsIntegrityViolation() {
        when(repo.save(any(AirTransportCompany.class)))
                .thenThrow(new IntegrityViolationException("Duplicate IATA code"));

        assertThrows(IntegrityViolationException.class,
                () -> controller.registerCompany("TAP Air Portugal", "TP", "TAP"));
        assertTrue(authz.wasCalled());
        verify(repo, times(1)).save(any(AirTransportCompany.class));
    }

    @Test
    void ensureDuplicateIcaoCodeThrowsIntegrityViolation() {
        when(repo.save(any(AirTransportCompany.class)))
                .thenThrow(new IntegrityViolationException("Duplicate ICAO code"));

        assertThrows(IntegrityViolationException.class,
                () -> controller.registerCompany("British Airways", "BA", "BAW"));
        assertTrue(authz.wasCalled());
    }

    @Test
    void ensureInvalidIcaoCodeIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> controller.registerCompany("Test", "TP", "INVALID_ICAO_TOO_LONG"));
        verifyNoInteractions(repo);
    }

    @Test
    void ensureEmptyDesignationIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> controller.registerCompany("", "TP", "TAP"));
    }
}
