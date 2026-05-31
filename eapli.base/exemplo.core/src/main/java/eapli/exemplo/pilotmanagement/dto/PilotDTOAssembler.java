package eapli.exemplo.pilotmanagement.dto;

import eapli.exemplo.pilotmanagement.domain.Pilot;

import java.util.ArrayList;
import java.util.List;

/**
 * Assembler responsible for converting {@link Pilot} domain entities into
 * {@link PilotDTO} data transfer objects.
 * <p>
 * This class sits at the boundary between the Application and Presentation
 * layers, ensuring that aggregate internals are never leaked beyond the
 * application service. It follows the Assembler pattern described in DDD
 * (Eric Evans, Chapter 6 — Application Layer).
 * </p>
 * <p>
 * Design Decision: The assembler reads from the Pilot's query methods
 * ({@code systemUsername()}, {@code companyIataCode()}, etc.) which return
 * immutable copies or value types — never exposing mutable internal state.
 * </p>
 *
 * @author US076
 */
public class PilotDTOAssembler {

    /**
     * Converts a single Pilot domain entity to its DTO representation.
     *
     * @param pilot the domain entity to convert
     * @return the corresponding PilotDTO
     */
    public PilotDTO toDTO(final Pilot pilot) {
        return new PilotDTO(
                pilot.systemUsername(),
                pilot.companyIataCode().toString(),
                pilot.certifiedAircraftModels().size(),
                pilot.isActive()
        );
    }

    /**
     * Converts an iterable of Pilot domain entities to a list of DTOs.
     *
     * @param pilots the domain entities to convert
     * @return a list of PilotDTO objects
     */
    public List<PilotDTO> toDTOList(final Iterable<Pilot> pilots) {
        final List<PilotDTO> dtos = new ArrayList<>();
        pilots.forEach(pilot -> dtos.add(toDTO(pilot)));
        return dtos;
    }
}
