package eapli.exemplo.aircraftmanagement.application;

import eapli.exemplo.aircraftmanagement.domain.*;
import eapli.exemplo.aircraftmanagement.repositories.AircraftModelRepository;
import eapli.exemplo.aircraftmanagement.repositories.AircraftRepository;
import eapli.exemplo.airportmanagement.domain.CountryCode;
import eapli.exemplo.collaboratormanagement.domain.Collaborator;
import eapli.exemplo.collaboratormanagement.repositories.CollaboratorRepository;
import eapli.exemplo.companymanagement.domain.AirTransportCompany;
import eapli.exemplo.companymanagement.domain.IataCode;
import eapli.exemplo.companymanagement.repositories.AirTransportCompanyRepository;
import eapli.exemplo.infrastructure.persistence.PersistenceContext;
import eapli.exemplo.usermanagement.domain.AlSafeRoles;
import eapli.framework.application.UseCaseController;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@UseCaseController
public class AddAircraftController {

    private final AuthorizationService authz;
    private final AircraftRepository aircraftRepo;
    private final AircraftModelRepository modelRepo;
    private final AirTransportCompanyRepository companyRepo;
    private final CollaboratorRepository collaboratorRepo;

    public AddAircraftController() {
        this.authz = AuthzRegistry.authorizationService();
        this.aircraftRepo = PersistenceContext.repositories().aircrafts();
        this.modelRepo = PersistenceContext.repositories().aircraftModels();
        this.companyRepo = PersistenceContext.repositories().companies();
        this.collaboratorRepo = PersistenceContext.repositories().collaborators();
    }

    public AddAircraftController(AuthorizationService authz, AircraftRepository aircraftRepo,
                                 AircraftModelRepository modelRepo, AirTransportCompanyRepository companyRepo) {
        this.authz = authz;
        this.aircraftRepo = aircraftRepo;
        this.modelRepo = modelRepo;
        this.companyRepo = companyRepo;
        this.collaboratorRepo = null; // for unit tests
    }

    public Iterable<AircraftModel> getAircraftModels() {
        return modelRepo.findAll();
    }

    public Iterable<AirTransportCompany> getAirTransportCompanies() {
        return companyRepo.findAll();
    }

    /**
     * Companies the current user may register aircraft for: admins see all;
     * air-transport collaborators see only their employer company.
     */
    public Iterable<AirTransportCompany> airTransportCompaniesForFleetRegistration() {
        authz.ensureAuthenticatedUserHasAnyOf(AlSafeRoles.ADMIN, AlSafeRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR);

        if (collaboratorRepo == null) {
            return companyRepo.findAll();
        }
        if (authz.isAuthenticatedUserAuthorizedTo(AlSafeRoles.ADMIN, AlSafeRoles.POWER_USER)) {
            return companyRepo.findAll();
        }
        final Optional<SystemUser> sessionUser = authz.session().map(s -> s.authenticatedUser());
        if (sessionUser.isEmpty()) {
            return companyRepo.findAll();
        }
        final String username = sessionUser.get().username().toString();
        for (final Collaborator c : collaboratorRepo.findAll()) {
            if (c.systemUsername().equals(username)) {
                final String employerIata = c.customerReferenceId();
                final Optional<AirTransportCompany> only = companyRepo.ofIdentity(new IataCode(employerIata));
                final List<AirTransportCompany> list = new ArrayList<>();
                only.ifPresent(list::add);
                return list.isEmpty() ? companyRepo.findAll() : list;
            }
        }
        return companyRepo.findAll();
    }

    public Set<String> getCertifiedEnginesForModel(AircraftModel model) {
        return model.certifiedEngines();
    }

    public Set<String> getCertifiedEnginesForModel(Long modelId) {
        return modelRepo.ofIdentity(modelId)
                .map(AircraftModel::certifiedEngines)
                .orElseThrow(() -> new IllegalArgumentException("Model not found."));
    }

    public Aircraft addAircraft(String regNumber, AircraftModel model, AirTransportCompany company, String engine,
                                int firstClass, int businessClass, int economyClass, String countryStr,
                                OperationalStatus operationalStatus) {

        authz.ensureAuthenticatedUserHasAnyOf(AlSafeRoles.ADMIN, AlSafeRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR);

        String username = null;
        final Optional<SystemUser> sessionUser = authz.session().map(s -> s.authenticatedUser());
        if (sessionUser.isPresent()) {
            username = sessionUser.get().username().toString();
        }

        return addAircraftForUser(username, regNumber, model, company, engine, firstClass, businessClass, economyClass, countryStr, operationalStatus);
    }

    public Aircraft addAircraftForUser(String username, String regNumber, AircraftModel model, AirTransportCompany company, String engine,
                                int firstClass, int businessClass, int economyClass, String countryStr,
                                OperationalStatus operationalStatus) {

        if (regNumber == null || regNumber.trim().isEmpty()) {
            throw new IllegalArgumentException("Aircraft registration number is required.");
        }
        if (engine == null || engine.trim().isEmpty()) {
            throw new IllegalArgumentException("Engine model must be selected.");
        }
        if (operationalStatus == null) {
            throw new IllegalArgumentException("Operational status is required.");
        }

        final String normalizedReg = regNumber.trim();
        final String normalizedEngine = engine.trim();

        // 1. Validate unique registration
        final AircraftRegistration reg = new AircraftRegistration(normalizedReg);
        if (aircraftRepo.containsOfIdentity(reg)) {
            throw new IllegalArgumentException("An aircraft with registration '" + normalizedReg + "' already exists.");
        }

        // 2. Validate engine certification
        if (!model.isEngineCertified(normalizedEngine)) {
            throw new IllegalArgumentException("The engine '" + normalizedEngine + "' is not certified for this model. Certified engines are: " + model.certifiedEngines());
        }

        // 3. Validate ATCC can only add to their own company
        if (collaboratorRepo != null && username != null) {
            for (final Collaborator c : collaboratorRepo.findAll()) {
                if (c.systemUsername().equals(username)) {
                    final String employerRef = c.customerReferenceId();
                    final String companyIata = company.identity().toString();
                    if (!employerRef.equals(companyIata)) {
                        throw new IllegalArgumentException(
                            "You can only add aircraft to your own company ('" + employerRef + "'). " +
                            "Selected company: '" + companyIata + "'.");
                    }
                    break;
                }
            }
        }

        // 4. Create Aircraft (domain constructor validates seats vs model capacity)
        if (countryStr == null || countryStr.trim().isEmpty()) {
            throw new IllegalArgumentException("Registration country code is required.");
        }
        Aircraft aircraft = new Aircraft(reg, model, company, normalizedEngine,
                firstClass, businessClass, economyClass, new CountryCode(countryStr.trim()),
                operationalStatus);

        return aircraftRepo.save(aircraft);
    }
}