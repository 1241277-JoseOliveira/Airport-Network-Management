package eapli.exemplo.app.web.auth;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    public static final String ATTR_USERNAME = "authenticatedUsername";
    public static final String ATTR_ROLES = "authenticatedRoles";

    private static final List<String> PUBLIC_PATHS = List.of();

    private final JwtService jwtService;

    public JwtAuthFilter(final JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    protected void doFilterInternal(
            final HttpServletRequest request,
            final HttpServletResponse response,
            final FilterChain filterChain) throws ServletException, IOException {

        final String path = request.getRequestURI();

        if ("OPTIONS".equalsIgnoreCase(request.getMethod()) || isPublic(path, request.getMethod())) {
            filterChain.doFilter(request, response);
            return;
        }

        final String header = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (header == null || !header.startsWith("Bearer ")) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json");
            response.getWriter().write("{\"error\":\"Missing or invalid Authorization header\"}");
            return;
        }

        final String token = header.substring(7);
        if (!jwtService.isValid(token)) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json");
            response.getWriter().write("{\"error\":\"Invalid or expired token\"}");
            return;
        }

        request.setAttribute(ATTR_USERNAME, jwtService.extractUsername(token));
        request.setAttribute(ATTR_ROLES, jwtService.extractRoles(token));
        filterChain.doFilter(request, response);
    }

    private boolean isPublic(final String path, final String method) {
        if (path.startsWith("/api/health")) {
            return true;
        }
        if ("/api/auth/login".equals(path) && "POST".equalsIgnoreCase(method)) {
            return true;
        }
        return "/api/signup".equals(path) && "POST".equalsIgnoreCase(method);
    }
}
