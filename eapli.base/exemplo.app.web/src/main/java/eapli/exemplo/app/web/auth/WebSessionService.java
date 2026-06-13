package eapli.exemplo.app.web.auth;

import eapli.exemplo.infrastructure.persistence.PersistenceContext;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import eapli.framework.infrastructure.authz.application.UserSession;
import eapli.framework.infrastructure.authz.domain.model.Role;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;
import eapli.framework.infrastructure.authz.domain.model.Username;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * Establishes the EAPLI singleton session for each HTTP request.
 * EAPLI's {@code AuthorizationService} is not thread-safe, so access is synchronized.
 */
@Service
public class WebSessionService {

    private static final Object SESSION_LOCK = new Object();

    public Optional<UserSession> authenticate(final String username, final String password) {
        synchronized (SESSION_LOCK) {
            try {
                return AuthzRegistry.authenticationService().authenticate(username, password);
            } finally {
                AuthzRegistry.authorizationService().clearSession();
            }
        }
    }

    public <T> T runWithSession(final String username, final Supplier<T> action) {
        synchronized (SESSION_LOCK) {
            final SystemUser user = PersistenceContext.repositories().users()
                    .ofIdentity(Username.valueOf(username))
                    .filter(SystemUser::isActive)
                    .orElseThrow(() -> new IllegalArgumentException("User not found or inactive: " + username));

            eapli.framework.infrastructure.authz.application.SessionBridge.establishSession(user);
            try {
                return action.get();
            } finally {
                eapli.framework.infrastructure.authz.application.SessionBridge.clearSession();
            }
        }
    }

    public void runWithSession(final String username, final Runnable action) {
        runWithSession(username, () -> {
            action.run();
            return null;
        });
    }

    public List<String> rolesOf(final UserSession session) {
        return session.authenticatedUser().roleTypes().stream()
                .map(Role::toString)
                .toList();
    }
}
