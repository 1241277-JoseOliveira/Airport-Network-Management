package eapli.exemplo.pilotmanagement.dto;

import eapli.framework.representations.dto.DTO;

/**
 * Data Transfer Object for the {@link eapli.exemplo.pilotmanagement.domain.Pilot}
 * aggregate.
 * <p>
 * This DTO is the only representation that crosses the Application Layer boundary
 * towards the Presentation Layer (UI). Using DTOs prevents exposing mutable domain
 * entities and upholds the anti-corruption layer principle of DDD.
 * </p>
 * <p>
 * All fields are {@code public final} — the DTO is immutable by design,
 * following the same convention used in {@code CollaboratorDTO}.
 * </p>
 *
 * @author US076
 */
@DTO
public class PilotDTO {

    /** The pilot's unique system username. */
    public final String systemUsername;

    /** The IATA code of the air transport company the pilot belongs to. */
    public final String companyIataCode;

    /** The number of aircraft models this pilot is certified to fly. */
    public final int certifiedModelsCount;

    /** Whether the pilot is currently active. */
    public final boolean active;

    /**
     * Creates a new PilotDTO with the given attributes.
     *
     * @param systemUsername     the pilot's system username
     * @param companyIataCode    the IATA code of the pilot's company
     * @param certifiedModelsCount the number of certified aircraft models
     * @param active             whether the pilot is active
     */
    public PilotDTO(final String systemUsername, final String companyIataCode,
                    final int certifiedModelsCount, final boolean active) {
        this.systemUsername = systemUsername;
        this.companyIataCode = companyIataCode;
        this.certifiedModelsCount = certifiedModelsCount;
        this.active = active;
    }

    @Override
    public String toString() {
        return systemUsername + " | Company: " + companyIataCode
                + " | Certifications: " + certifiedModelsCount
                + " | " + (active ? "Active" : "Inactive");
    }
}
