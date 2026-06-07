package eapli.exemplo.pilotmanagement.application;

import eapli.exemplo.aircraftmanagement.domain.AircraftModel;
import eapli.exemplo.aircraftmanagement.repositories.AircraftModelRepository;
import eapli.exemplo.collaboratormanagement.domain.*;
import eapli.exemplo.collaboratormanagement.repositories.CollaboratorRepository;
import eapli.exemplo.companymanagement.domain.IataCode;
import eapli.exemplo.infrastructure.persistence.PersistenceContext;
import eapli.exemplo.pilotmanagement.domain.Pilot;
import eapli.exemplo.pilotmanagement.repositories.PilotRepository;
import eapli.exemplo.usermanagement.domain.AlSafeRoles;
import eapli.framework.application.UseCaseController;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import eapli.framework.infrastructure.authz.application.UserManagementService;
import eapli.framework.infrastructure.authz.domain.model.Role;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;
import eapli.framework.infrastructure.authz.domain.model.Username;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

@UseCaseController
public class AddPilotController {

    private final AuthorizationService authz;
    private final UserManagementService userSvc;
    private final CollaboratorRepository collaboratorRepo;
    private final PilotRepository pilotRepo;
    private final AircraftModelRepository aircraftModelRepo;

    public AddPilotController() {
        this.authz = AuthzRegistry.authorizationService();
        this.userSvc = AuthzRegistry.userService();
        this.collaboratorRepo = PersistenceContext.repositories().collaborators();
        this.pilotRepo = PersistenceContext.repositories().pilots();
        this.aircraftModelRepo = PersistenceContext.repositories().aircraftModels();
    }

    public AddPilotController(final AuthorizationService authz, final UserManagementService userSvc,
                              final CollaboratorRepository collaboratorRepo, final PilotRepository pilotRepo,
                              final AircraftModelRepository aircraftModelRepo) {
        this.authz = authz;
        this.userSvc = userSvc;
        this.collaboratorRepo = collaboratorRepo;
        this.pilotRepo = pilotRepo;
        this.aircraftModelRepo = aircraftModelRepo;
    }

    public Iterable<AircraftModel> getAvailableAircraftModels() {
        authz.ensureAuthenticatedUserHasAnyOf(AlSafeRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR, AlSafeRoles.ADMIN, AlSafeRoles.POWER_USER);
        return aircraftModelRepo.findAll();
    }

    public String getLoggedInUserCompany() {
        String loggedUsername = authz.session().map(s -> s.authenticatedUser().username().toString()).orElse(null);
        if (loggedUsername == null) {
            return null;
        }
        // Iterate collaborators list to find matching username
        for (Collaborator c : collaboratorRepo.findAll()) {
            if (c.systemUsername().equals(loggedUsername)) {
                return c.customerReferenceId();
            }
        }
        return null;
    }

    public Pilot addPilot(final String username, final String password, final String firstName, final String lastName,
                          final String email, final String phoneNumber, final String companyIata,
                          final Set<Long> certifiedModelIds) {

        authz.ensureAuthenticatedUserHasAnyOf(AlSafeRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR, AlSafeRoles.ADMIN, AlSafeRoles.POWER_USER);
        return addPilotForUser(username, password, firstName, lastName, email, phoneNumber, companyIata, certifiedModelIds);
    }

    public Pilot addPilotForUser(final String username, final String password, final String firstName, final String lastName,
                          final String email, final String phoneNumber, final String companyIata,
                          final Set<Long> certifiedModelIds) {

        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Pilot username is required.");
        }
        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("Collaborator email is required.");
        }
        if (phoneNumber == null || phoneNumber.trim().isEmpty()) {
            throw new IllegalArgumentException("Collaborator phone number is required.");
        }

        final String cleanUsername = username.trim();
        final String cleanEmail = email.trim();
        final String cleanPhone = phoneNumber.trim();

        if (!isValidEmail(cleanEmail)) {
            throw new IllegalArgumentException("Invalid email address.");
        }
        if (!isValidPhone(cleanPhone)) {
            throw new IllegalArgumentException("Invalid phone number.");
        }

        if (isUsernameExists(cleanUsername)) {
            throw new IllegalArgumentException("Username already exists.");
        }
        if (isEmailExists(cleanEmail)) {
            throw new IllegalArgumentException("Email already exists.");
        }
        if (isPhoneExists(cleanPhone)) {
            throw new IllegalArgumentException("Phone number already exists.");
        }

        if (certifiedModelIds == null || certifiedModelIds.isEmpty()) {
            throw new IllegalArgumentException("A pilot must have at least one certified aircraft model.");
        }

        // Validate aircraft models exist
        for (Long modelId : certifiedModelIds) {
            if (!aircraftModelRepo.ofIdentity(modelId).isPresent()) {
                throw new IllegalArgumentException("Aircraft model with ID " + modelId + " does not exist.");
            }
        }

        final IataCode companyCode = IataCode.valueOf(companyIata);

        // 4. Register SystemUser with role PILOT
        final Set<Role> roles = new HashSet<>();
        roles.add(AlSafeRoles.PILOT);
        final SystemUser sysUser = userSvc.registerNewUser(cleanUsername, password, firstName, lastName, cleanEmail, roles);

        // 5. Register Collaborator with position "Pilot"
        final EmployerReference employer = new EmployerReference(companyIata, CustomerType.AIR_TRANSPORT_COMPANY);
        final Position position = new Position("Pilot");
        final SecurityClearance clearance = new SecurityClearance(LocalDate.now().plusYears(5)); // Default 5 years
        final Collaborator collaborator = new Collaborator(cleanUsername, employer, position, clearance, cleanEmail, cleanPhone);
        collaboratorRepo.save(collaborator);

        // 6. Create and Save Pilot Aggregate
        final Pilot pilot = new Pilot(cleanUsername, companyCode, certifiedModelIds);
        return pilotRepo.save(pilot);
    }

    public boolean isValidEmail(final String email) {
        if (email == null) return false;
        return email.trim().matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    }

    public boolean isValidPhone(final String phone) {
        if (phone == null) return false;
        return phone.trim().matches("^(\\+[0-9]{1,3})?[0-9]{9}$");
    }

    public boolean isUsernameExists(final String username) {
        if (username == null || username.trim().isEmpty()) {
            return false;
        }
        final String cleanUsername = username.trim();
        if (pilotRepo.findByUsername(cleanUsername).isPresent()) {
            return true;
        }
        if (userSvc.userOfIdentity(Username.valueOf(cleanUsername)).isPresent()) {
            return true;
        }
        for (Collaborator c : collaboratorRepo.findAll()) {
            if (c.systemUsername().equalsIgnoreCase(cleanUsername)) {
                return true;
            }
        }
        return false;
    }

    public boolean isEmailExists(final String email) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        final String cleanEmail = email.trim();
        for (SystemUser su : userSvc.allUsers()) {
            if (su.email().toString().equalsIgnoreCase(cleanEmail)) {
                return true;
            }
        }
        for (Collaborator c : collaboratorRepo.findAll()) {
            if (c.email().equalsIgnoreCase(cleanEmail)) {
                return true;
            }
        }
        return false;
    }

    public boolean isPhoneExists(final String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            return false;
        }
        final String cleanPhone = phone.trim();
        for (Collaborator c : collaboratorRepo.findAll()) {
            if (c.phoneNumber().equalsIgnoreCase(cleanPhone)) {
                return true;
            }
        }
        return false;
    }
}
