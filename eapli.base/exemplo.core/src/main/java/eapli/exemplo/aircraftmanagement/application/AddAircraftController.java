package eapli.exemplo.aircraftmanagement.application;

import eapli.exemplo.aircraftmanagement.domain.*;
import eapli.exemplo.aircraftmanagement.repositories.AircraftModelRepository;
import eapli.exemplo.aircraftmanagement.repositories.AircraftRepository;
import eapli.exemplo.airportmanagement.domain.CountryCode;
import eapli.exemplo.collaboratormanagement.domain.Collaborator;
import eapli.exemplo.collaboratormanagement.repositories.CollaboratorRepository;
import eapli.exemplo.companymanagement.domain.AirTransportCompany;
import eapli.exemplo.companymanagement.repositories.AirTransportCompanyRepository;
import eapli.exemplo.infrastructure.persistence.PersistenceContext;
import eapli.exemplo.usermanagement.domain.AlSafeRoles;
import eapli.framework.application.UseCaseController;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;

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

    public Set<String> getCertifiedEnginesForModel(AircraftModel model) {
        return model.certifiedEngines();
    }

    public Set<String> getCertifiedEnginesForModel(Long modelId) {
        return modelRepo.ofIdentity(modelId)
                .map(AircraftModel::certifiedEngines)
                .orElseThrow(() -> new IllegalArgumentException("Model not found."));
    }

    public Aircraft addAircraft(String regNumber, AircraftModel model, AirTransportCompany company, String engine,
                                int firstClass, int businessClass, int economyClass, String countryStr) {

        authz.ensureAuthenticatedUserHasAnyOf(AlSafeRoles.ADMIN, AlSafeRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR);

        // 1. Validate unique registration
        final AircraftRegistration reg = new AircraftRegistration(regNumber);
        if (aircraftRepo.containsOfIdentity(reg)) {
            throw new IllegalArgumentException("An aircraft with registration '" + regNumber + "' already exists.");
        }

        // 2. Validate engine certification
        if (!model.isEngineCertified(engine)) {
            throw new IllegalArgumentException("The engine '" + engine + "' is not certified for this model. Certified engines are: " + model.certifiedEngines());
        }

        // 3. Validate ATCC can only add to their own company
        if (collaboratorRepo != null) {
            final Optional<SystemUser> sessionUser = authz.session()
                    .map(s -> s.authenticatedUser());
            if (sessionUser.isPresent()) {
                final String username = sessionUser.get().username().toString();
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
        }

        // 4. Create Aircraft (domain constructor validates seats vs model capacity)
        Aircraft aircraft = new Aircraft(reg, model, company, engine,
                firstClass, businessClass, economyClass, new CountryCode(countryStr),
                OperationalStatus.ACTIVE);

        return aircraftRepo.save(aircraft);
    }
}