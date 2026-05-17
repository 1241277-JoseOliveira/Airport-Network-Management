package eapli.exemplo.usermanagement.domain;

import eapli.framework.infrastructure.authz.domain.model.Role;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AlSafeRolesTest {

    @Test
    void ensureAdminRoleIsDefined() {
        assertNotNull(AlSafeRoles.ADMIN);
        assertEquals("ADMIN", AlSafeRoles.ADMIN.toString());
    }

    @Test
    void ensureBackofficeOperatorRoleIsDefined() {
        assertNotNull(AlSafeRoles.BACKOFFICE_OPERATOR);
        assertEquals("BACKOFFICE_OPERATOR", AlSafeRoles.BACKOFFICE_OPERATOR.toString());
    }

    @Test
    void ensureNonUserValuesContainsAllAssignableRoles() {
        Role[] nonUser = AlSafeRoles.nonUserValues();
        assertTrue(contains(nonUser, AlSafeRoles.ADMIN));
        assertTrue(contains(nonUser, AlSafeRoles.BACKOFFICE_OPERATOR));
        assertTrue(contains(nonUser, AlSafeRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR));
        assertTrue(contains(nonUser, AlSafeRoles.PILOT));
        assertTrue(contains(nonUser, AlSafeRoles.FLIGHT_CONTROL_OPERATOR));
        assertTrue(contains(nonUser, AlSafeRoles.WEATHER_PERSON));
    }

    @Test
    void ensureNonUserValuesDoesNotContainUtente() {
        Role[] nonUser = AlSafeRoles.nonUserValues();
        assertFalse(contains(nonUser, AlSafeRoles.UTENTE));
    }

    @Test
    void ensureNonUserValuesDoesNotContainPowerUser() {
        Role[] nonUser = AlSafeRoles.nonUserValues();
        assertFalse(contains(nonUser, AlSafeRoles.POWER_USER));
    }

    private boolean contains(Role[] roles, Role target) {
        for (Role r : roles) {
            if (r.equals(target)) return true;
        }
        return false;
    }
}
