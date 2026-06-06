package eapli.exemplo.collaboratormanagement.application;

import eapli.exemplo.collaboratormanagement.domain.*;
import eapli.exemplo.collaboratormanagement.repositories.CollaboratorRepository;
import eapli.exemplo.infrastructure.persistence.PersistenceContext;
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
import java.util.Set;
import java.util.TreeSet;
 
@UseCaseController
public class AddCollaboratorController {
 
    private final AuthorizationService authz;
    private final UserManagementService userSvc;
    private final CollaboratorRepository repo;
    private final eapli.framework.infrastructure.authz.domain.repositories.UserRepository userRepo;
    private final eapli.exemplo.companymanagement.repositories.AirTransportCompanyRepository airTransportCompanyRepo;
    private final eapli.exemplo.aircontrolarea.repositories.AirControlAreaRepository airControlAreaRepo;
 
    // Construtor vazio usado pela UI (vai buscar os serviços reais)
    public AddCollaboratorController() {
        this.authz = AuthzRegistry.authorizationService();
        this.userSvc = AuthzRegistry.userService();
        this.repo = PersistenceContext.repositories().collaborators();
        this.userRepo = PersistenceContext.repositories().users();
        this.airTransportCompanyRepo = PersistenceContext.repositories().companies();
        this.airControlAreaRepo = PersistenceContext.repositories().airControlAreas();
    }
  
    // Construtor com parâmetros usado pelos Testes (permite injetar os Mocks)
    public AddCollaboratorController(AuthorizationService authz, UserManagementService userSvc, CollaboratorRepository repo, eapli.framework.infrastructure.authz.domain.repositories.UserRepository userRepo, eapli.exemplo.companymanagement.repositories.AirTransportCompanyRepository airTransportCompanyRepo, eapli.exemplo.aircontrolarea.repositories.AirControlAreaRepository airControlAreaRepo) {
        this.authz = authz;
        this.userSvc = userSvc;
        this.repo = repo;
        this.userRepo = userRepo;
        this.airTransportCompanyRepo = airTransportCompanyRepo;
        this.airControlAreaRepo = airControlAreaRepo;
    }
 
    public Collaborator addCollaborator(String username, String password, String firstName, String lastName,
                                        String email, String phoneNumber, String employerId, CustomerType type,
                                        String positionTitle, LocalDate clearanceDate) {
 
        authz.ensureAuthenticatedUserHasAnyOf(AlSafeRoles.BACKOFFICE_OPERATOR, AlSafeRoles.ADMIN, AlSafeRoles.POWER_USER);
 
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Username is required.");
        }
        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("Email is required.");
        }
        if (phoneNumber == null || phoneNumber.trim().isEmpty()) {
            throw new IllegalArgumentException("Phone number is required.");
        }
 
        final String cleanUsername = username.trim();
        final String cleanEmail = email.trim();
        final String cleanPhone = phoneNumber.trim();
 
        if (isUsernameExists(cleanUsername)) {
            throw new IllegalArgumentException("Username already exists.");
        }
        if (!isValidEmail(cleanEmail)) {
            throw new IllegalArgumentException("Invalid email format.");
        }
        if (isEmailExists(cleanEmail)) {
            throw new IllegalArgumentException("Email already exists.");
        }
        if (!isValidPhone(cleanPhone)) {
            throw new IllegalArgumentException("Invalid phone format.");
        }
        if (isPhoneExists(cleanPhone)) {
            throw new IllegalArgumentException("Phone number already exists.");
        }
        if (clearanceDate == null || clearanceDate.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Security clearance must have a valid future date.");
        }
 
        Set<Role> roles = new HashSet<>();
        
        if (positionTitle != null && (positionTitle.equalsIgnoreCase("Pilot") || positionTitle.equalsIgnoreCase("Senior Pilot"))) {
            roles.add(AlSafeRoles.PILOT);
        } else if (positionTitle != null && positionTitle.equalsIgnoreCase("Flight Control Operator")) {
            roles.add(AlSafeRoles.FLIGHT_CONTROL_OPERATOR);
        } else if (positionTitle != null && positionTitle.equalsIgnoreCase("Weather Specialist")) {
            roles.add(AlSafeRoles.WEATHER_PERSON);
        } else if (type == CustomerType.AIR_TRANSPORT_COMPANY) {
            roles.add(AlSafeRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR);
        } else if (type == CustomerType.AIR_CONTROL_AREA) {
            roles.add(AlSafeRoles.FLIGHT_CONTROL_OPERATOR);
        } else {
            roles.add(AlSafeRoles.CUSTOMER_COLLABORATOR);
        }
 
        final var userBuilder = eapli.exemplo.usermanagement.domain.UserBuilderHelper.builder();
        userBuilder.withUsername(cleanUsername).withPassword(password).withName(firstName, lastName)
                .withEmail(cleanEmail).withRoles(roles);
        final var newUser = userBuilder.build();
        SystemUser sysUser = userRepo.save(newUser);
 
        EmployerReference employer = new EmployerReference(employerId, type);
        Position position = new Position(positionTitle);
        SecurityClearance clearance = new SecurityClearance(clearanceDate);
 
        Collaborator collaborator = new Collaborator(
                sysUser.username().toString(), employer, position, clearance, cleanEmail, cleanPhone);
 
        return repo.save(collaborator);
    }
 
    public boolean isUsernameExists(final String username) {
        if (username == null || username.trim().isEmpty()) {
            return false;
        }
        final String cleanUsername = username.trim();
        if (userSvc.userOfIdentity(Username.valueOf(cleanUsername)).isPresent()) {
            return true;
        }
        for (Collaborator c : repo.findAll()) {
            if (c.systemUsername() != null && c.systemUsername().equalsIgnoreCase(cleanUsername)) {
                return true;
            }
        }
        return false;
    }
 
    public boolean isValidEmail(final String email) {
        if (email == null) return false;
        return email.trim().matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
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
        for (Collaborator c : repo.findAll()) {
            if (c.email() != null && c.email().equalsIgnoreCase(cleanEmail)) {
                return true;
            }
        }
        return false;
    }
 
    public boolean isValidPhone(final String phone) {
        if (phone == null) return false;
        return phone.trim().matches("^\\+?[0-9]{9,15}$");
    }
 
    public boolean isPhoneExists(final String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            return false;
        }
        final String cleanPhone = phone.trim();
        for (Collaborator c : repo.findAll()) {
            if (c.phoneNumber() != null && c.phoneNumber().equalsIgnoreCase(cleanPhone)) {
                return true;
            }
        }
        return false;
    }
 
    public Set<String> getExistingPositions() {
        Set<String> positions = new TreeSet<>();
        positions.add("Pilot");
        positions.add("Senior Pilot");
        positions.add("Operations Manager");
        positions.add("Flight Control Operator");
        positions.add("Weather Specialist");
        for (Collaborator c : repo.findAll()) {
            if (c.positionTitle() != null) {
                positions.add(c.positionTitle());
            }
        }
        return positions;
    }

    public Iterable<eapli.exemplo.collaboratormanagement.dto.CustomerDTO> getAirTransportCompanies() {
        java.util.List<eapli.exemplo.collaboratormanagement.dto.CustomerDTO> dtos = new java.util.ArrayList<>();
        for (var c : airTransportCompanyRepo.findAll()) {
            dtos.add(new eapli.exemplo.collaboratormanagement.dto.CustomerDTO(c.identity().toString()));
        }
        return dtos;
    }

    public Iterable<eapli.exemplo.collaboratormanagement.dto.CustomerDTO> getAirControlAreas() {
        java.util.List<eapli.exemplo.collaboratormanagement.dto.CustomerDTO> dtos = new java.util.ArrayList<>();
        for (var a : airControlAreaRepo.findAll()) {
            dtos.add(new eapli.exemplo.collaboratormanagement.dto.CustomerDTO(a.areaCode().toString()));
        }
        return dtos;
    }
}