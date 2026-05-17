package eapli.exemplo.usermanagement.domain;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class ExemploPasswordPolicyTest {

    private final ExemploPasswordPolicy policy = new ExemploPasswordPolicy();

    @Test
    public void ensurePasswordIsStrongAndSatisfiesPolicy() {
        // Passwords válidas (pelo menos 6 chars, 1 maiúscula, 1 número)
        assertTrue(policy.isSatisfiedBy("Password1"));
        assertTrue(policy.isSatisfiedBy("AlSafe2024!"));
    }

    @Test
    public void ensurePasswordFailsIfTooShort() {
        // Menos de 6 caracteres (mesmo tendo número e maiúscula)
        assertFalse(policy.isSatisfiedBy("Pas1"));
    }

    @Test
    public void ensurePasswordFailsIfNoDigit() {
        // Sem números
        assertFalse(policy.isSatisfiedBy("PasswordStrong"));
    }

    @Test
    public void ensurePasswordFailsIfNoUppercase() {
        // Sem letras maiúsculas
        assertFalse(policy.isSatisfiedBy("password123"));
    }

    @Test
    public void ensurePasswordFailsIfNullOrEmpty() {
        assertFalse(policy.isSatisfiedBy(null));
        assertFalse(policy.isSatisfiedBy(""));
        assertFalse(policy.isSatisfiedBy("   "));
    }

    // ── Password Strength Tests ────────────────

    @Test
    public void ensurePasswordStrengthIsWeakForMinLength() {
        assertEquals(ExemploPasswordPolicy.PasswordStrength.WEAK,
                policy.strength("Pass1"));
    }

    @Test
    public void ensurePasswordStrengthIsGoodForEightCharsWithoutSpecial() {
        assertEquals(ExemploPasswordPolicy.PasswordStrength.GOOD,
                policy.strength("Password1"));
    }

    @Test
    public void ensurePasswordStrengthIsExcellentForTwelveChars() {
        assertEquals(ExemploPasswordPolicy.PasswordStrength.EXCELENT,
                policy.strength("Password12345"));
    }

    @Test
    public void ensurePasswordStrengthIsExcellentForEightCharsWithSpecial() {
        assertEquals(ExemploPasswordPolicy.PasswordStrength.EXCELENT,
                policy.strength("Pass1#!?"));
    }
}