package eapli.exemplo.app.web.auth;

import jakarta.servlet.http.HttpServletRequest;

public final class AuthRequestSupport {

    private AuthRequestSupport() {
    }

    public static String username(final HttpServletRequest request) {
        return (String) request.getAttribute(JwtAuthFilter.ATTR_USERNAME);
    }

    @SuppressWarnings("unchecked")
    public static java.util.List<String> roles(final HttpServletRequest request) {
        return (java.util.List<String>) request.getAttribute(JwtAuthFilter.ATTR_ROLES);
    }
}
