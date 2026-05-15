package eapli.exemplo.usermanagement.application;

import eapli.framework.general.domain.model.EmailAddress;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;

import java.lang.reflect.Field;

/**
 * Updates {@link SystemUser} email when the framework does not expose a public mutator.
 */
public final class SystemUserEmailUpdater {

    private SystemUserEmailUpdater() {
    }

    public static void updateEmail(final SystemUser user, final String newEmail) {
        try {
            final Field emailField = SystemUser.class.getDeclaredField("email");
            emailField.setAccessible(true);
            emailField.set(user, EmailAddress.valueOf(newEmail));
        } catch (final ReflectiveOperationException | IllegalArgumentException e) {
            throw new IllegalArgumentException("Email inválido ou não foi possível atualizar o utilizador.", e);
        }
    }
}
