package eapli.exemplo.app.web.support;

import eapli.exemplo.app.web.auth.AuthRequestSupport;
import eapli.exemplo.app.web.auth.WebSessionService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Component;

import java.util.function.Supplier;

@Component
public class WebApiRunner {

    private final WebSessionService sessionService;

    public WebApiRunner(final WebSessionService sessionService) {
        this.sessionService = sessionService;
    }

    public <T> T run(final HttpServletRequest request, final Supplier<T> action) {
        return sessionService.runWithSession(AuthRequestSupport.username(request), action);
    }

    public void runVoid(final HttpServletRequest request, final Runnable action) {
        sessionService.runWithSession(AuthRequestSupport.username(request), action);
    }
}
