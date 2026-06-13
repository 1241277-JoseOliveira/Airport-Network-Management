package eapli.exemplo.app.web.api;

import eapli.exemplo.app.web.auth.AuthRequestSupport;
import eapli.exemplo.app.web.auth.JwtService;
import eapli.exemplo.app.web.auth.WebSessionService;
import eapli.exemplo.app.web.dto.LoginRequest;
import eapli.exemplo.app.web.dto.LoginResponse;
import eapli.exemplo.app.web.dto.UserProfileResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final WebSessionService sessionService;
    private final JwtService jwtService;

    public AuthController(final WebSessionService sessionService, final JwtService jwtService) {
        this.sessionService = sessionService;
        this.jwtService = jwtService;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody final LoginRequest request) {
        if (request.username() == null || request.username().isBlank()
                || request.password() == null || request.password().isBlank()) {
            return ResponseEntity.badRequest().body(new eapli.exemplo.app.web.dto.ErrorResponse(
                    "Username and password are required"));
        }

        final var maybeSession = sessionService.authenticate(request.username(), request.password());
        if (maybeSession.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new eapli.exemplo.app.web.dto.ErrorResponse("Invalid credentials"));
        }

        final var roles = sessionService.rolesOf(maybeSession.get());
        final String token = jwtService.generateToken(request.username(), roles);
        return ResponseEntity.ok(new LoginResponse(token, request.username(), roles));
    }

    @GetMapping("/me")
    public UserProfileResponse me(final HttpServletRequest request) {
        return new UserProfileResponse(
                AuthRequestSupport.username(request),
                AuthRequestSupport.roles(request));
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout() {
        return ResponseEntity.noContent().build();
    }
}
