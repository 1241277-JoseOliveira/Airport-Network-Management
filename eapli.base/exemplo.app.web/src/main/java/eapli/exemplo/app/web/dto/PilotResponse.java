package eapli.exemplo.app.web.dto;

public record PilotResponse(
        String username,
        String company,
        int certifiedModelsCount,
        boolean active) {
}
