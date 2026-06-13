package eapli.exemplo.app.web.api;

import eapli.exemplo.app.web.support.EntityMappers;
import eapli.exemplo.app.web.support.WebApiRunner;
import eapli.exemplo.usermanagement.application.ActivateUserController;
import eapli.exemplo.usermanagement.application.AddUserController;
import eapli.exemplo.usermanagement.application.DeactivateUserController;
import eapli.exemplo.usermanagement.application.ListBackofficeUsersController;
import eapli.exemplo.usermanagement.domain.AlSafeRoles;
import eapli.framework.infrastructure.authz.domain.model.Role;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;
import eapli.framework.infrastructure.authz.domain.model.Username;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/users")
public class UserManagementController {

    private final WebApiRunner runner;

    public UserManagementController(final WebApiRunner runner) {
        this.runner = runner;
    }

    @GetMapping
    public List<Map<String, Object>> listBackofficeUsers(final HttpServletRequest request) {
        return runner.run(request, () -> EntityMappers.mapAll(
                new ListBackofficeUsersController().backofficeUsers(), EntityMappers::user));
    }

    @GetMapping("/inactive")
    public List<Map<String, Object>> listInactive(final HttpServletRequest request) {
        return runner.run(request, () -> EntityMappers.mapAll(
                new ActivateUserController().deactivatedUsers(), EntityMappers::user));
    }

    @GetMapping("/active")
    public List<Map<String, Object>> listActive(final HttpServletRequest request) {
        return runner.run(request, () -> EntityMappers.mapAll(
                new DeactivateUserController().activeUsers(), EntityMappers::user));
    }

    @PostMapping
    public Map<String, Object> addUser(@RequestBody final Map<String, Object> body, final HttpServletRequest request) {
        return runner.run(request, () -> {
            final Set<Role> roles = parseRoles(body);
            final SystemUser user = new AddUserController().addUser(
                    str(body, "username"), str(body, "password"), str(body, "firstName"),
                    str(body, "lastName"), str(body, "email"), roles);
            return EntityMappers.user(user);
        });
    }

    @PostMapping("/activate")
    public Map<String, Object> activate(@RequestBody final Map<String, String> body, final HttpServletRequest request) {
        return runner.run(request, () -> {
            final SystemUser target = findUser(new ActivateUserController().deactivatedUsers(), body.get("username"));
            return EntityMappers.user(new ActivateUserController().activateUser(target));
        });
    }

    @PostMapping("/deactivate")
    public Map<String, Object> deactivate(@RequestBody final Map<String, String> body, final HttpServletRequest request) {
        return runner.run(request, () -> {
            final SystemUser target = findUser(new DeactivateUserController().activeUsers(), body.get("username"));
            return EntityMappers.user(new DeactivateUserController().deactivateUser(target));
        });
    }

    @GetMapping("/roles")
    public List<String> assignableRoles() {
        return List.of(AlSafeRoles.nonUserValues()).stream().map(Role::toString).toList();
    }

    private static Set<Role> parseRoles(final Map<String, Object> body) {
        @SuppressWarnings("unchecked")
        final List<String> roleNames = (List<String>) body.get("roles");
        return roleNames.stream().map(Role::valueOf).collect(Collectors.toSet());
    }

    private static SystemUser findUser(final Iterable<SystemUser> users, final String username) {
        for (final SystemUser u : users) {
            if (u.username().equals(Username.valueOf(username))) {
                return u;
            }
        }
        throw new IllegalArgumentException("User not found: " + username);
    }

    private static String str(final Map<String, Object> body, final String key) {
        final Object v = body.get(key);
        return v == null ? "" : v.toString();
    }
}
