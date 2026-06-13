package eapli.exemplo.app.web.api;

import eapli.exemplo.app.web.support.EntityMappers;
import eapli.exemplo.app.web.support.WebApiRunner;
import eapli.exemplo.myutente.application.SignupController;
import eapli.exemplo.utentemanagement.application.AcceptRefuseSignupRequestControllerTxImpl;
import eapli.exemplo.utentemanagement.domain.SignupRequest;
import eapli.framework.infrastructure.authz.domain.model.Username;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/signup")
public class SignupWebController {

    private final WebApiRunner runner;

    public SignupWebController(final WebApiRunner runner) {
        this.runner = runner;
    }

    @PostMapping
    public Map<String, Object> publicSignup(@RequestBody final Map<String, String> body) {
        final SignupRequest req = new SignupController().signup(
                body.get("username"), body.get("password"), body.get("firstName"),
                body.get("lastName"), body.get("email"), body.get("mecanographicNumber"));
        return EntityMappers.signupRequest(req);
    }

    @GetMapping("/pending")
    public List<Map<String, Object>> pending(final HttpServletRequest request) {
        return runner.run(request, () -> EntityMappers.mapAll(
                new AcceptRefuseSignupRequestControllerTxImpl().listPendingSignupRequests(),
                EntityMappers::signupRequest));
    }

    @PostMapping("/accept")
    public Map<String, Object> accept(@RequestBody final Map<String, String> body, final HttpServletRequest request) {
        return runner.run(request, () -> {
            final SignupRequest target = findPending(body.get("username"));
            return EntityMappers.signupRequest(
                    new AcceptRefuseSignupRequestControllerTxImpl().acceptSignupRequest(target));
        });
    }

    @PostMapping("/refuse")
    public Map<String, Object> refuse(@RequestBody final Map<String, String> body, final HttpServletRequest request) {
        return runner.run(request, () -> {
            final SignupRequest target = findPending(body.get("username"));
            return EntityMappers.signupRequest(
                    new AcceptRefuseSignupRequestControllerTxImpl().refuseSignupRequest(target));
        });
    }

    private static SignupRequest findPending(final String username) {
        for (final SignupRequest s : new AcceptRefuseSignupRequestControllerTxImpl().listPendingSignupRequests()) {
            if (s.username().equals(Username.valueOf(username))) {
                return s;
            }
        }
        throw new IllegalArgumentException("Pending signup not found: " + username);
    }
}
