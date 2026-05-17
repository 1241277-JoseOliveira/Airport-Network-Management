package eapli.exemplo.infrastructure.bootstrapers.demo;

import eapli.exemplo.collaboratormanagement.domain.*;
import eapli.exemplo.collaboratormanagement.repositories.CollaboratorRepository;
import eapli.exemplo.infrastructure.persistence.PersistenceContext;
import eapli.framework.actions.Action;
import eapli.framework.domain.repositories.ConcurrencyException;
import eapli.framework.domain.repositories.IntegrityViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDate;

/**
 * Bootstrapper for demo Collaborator records.
 * <p>
 * IMPORTANT: This bootstrapper does NOT create SystemUsers. The SystemUsers
 * (pilot1, atc1, fco1, weather1) must already exist, having been created by
 * {@link BackofficeUsersBootstrapper}. This class only creates the domain-level
 * {@link Collaborator} aggregate linking the username to an employer, position,
 * and clearance.
 * </p>
 */
public class CollaboratorBootstrapper implements Action {
    private static final Logger LOGGER = LoggerFactory.getLogger(CollaboratorBootstrapper.class);

    @Override
    public boolean execute() {
        final CollaboratorRepository repo = PersistenceContext.repositories().collaborators();

        // pilot1 works for TAP Air Portugal (IATA: TP)
        createCollaborator(repo, "pilot1", "TP", CustomerType.AIR_TRANSPORT_COMPANY,
                "Senior Pilot", LocalDate.now().plusYears(1),
                "carlos.ferreira@alsafe.com", "912345678");

        // atc1 works for Lufthansa (IATA: LH)
        createCollaborator(repo, "atc1", "LH", CustomerType.AIR_TRANSPORT_COMPANY,
                "Operations Manager", LocalDate.now().plusYears(2),
                "sofia.martins@alsafe.com", "912345679");

        // fco1 works in Air Control Area EUR01
        createCollaborator(repo, "fco1", "EUR01", CustomerType.AIR_CONTROL_AREA,
                "Flight Control Operator", LocalDate.now().plusYears(1),
                "ana.costa@alsafe.com", "912345680");

        // weather1 works in Air Control Area USA01
        createCollaborator(repo, "weather1", "USA01", CustomerType.AIR_CONTROL_AREA,
                "Weather Specialist", LocalDate.now().plusYears(3),
                "pedro.santos@alsafe.com", "912345681");

        return true;
    }

    private void createCollaborator(final CollaboratorRepository repo,
                                     final String systemUsername, final String employerId,
                                     final CustomerType type, final String positionTitle,
                                     final LocalDate clearanceDate,
                                     final String email, final String phone) {
        try {
            final EmployerReference employer = new EmployerReference(employerId, type);
            final Position position = new Position(positionTitle);
            final SecurityClearance clearance = new SecurityClearance(clearanceDate);

            final Collaborator collaborator = new Collaborator(
                    systemUsername, employer, position, clearance, email, phone);

            repo.save(collaborator);
            LOGGER.info("-> Collaborator '{}' bootstrapped successfully.", systemUsername);
        } catch (final IntegrityViolationException | ConcurrencyException e) {
            LOGGER.warn("-> Collaborator '{}' already exists ({})", systemUsername, e.getMessage());
        }
    }
}
