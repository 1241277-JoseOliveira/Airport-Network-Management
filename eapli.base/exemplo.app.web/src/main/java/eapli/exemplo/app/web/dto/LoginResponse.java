package eapli.exemplo.app.web.dto;

import java.util.List;

public record LoginResponse(String token, String username, List<String> roles) {
}
