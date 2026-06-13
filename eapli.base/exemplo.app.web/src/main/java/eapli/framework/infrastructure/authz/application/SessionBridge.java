package eapli.framework.infrastructure.authz.application;

import eapli.framework.infrastructure.authz.domain.model.SystemUser;

/**
 * Bridges HTTP requests into the EAPLI singleton {@link AuthorizationService}
 * session. Lives in the EAPLI authz package so it can call package-private
 * session methods without modifying the framework.
 */
public final class SessionBridge {

    private SessionBridge() {
    }

    public static void establishSession(final SystemUser user) {
        final AuthorizationService authz = (AuthorizationService) AuthzRegistry.authorizationService();
        authz.createSessionForUser(user);
    }

    public static void clearSession() {
        AuthzRegistry.authorizationService().clearSession();
    }
}
