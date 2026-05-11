package eapli.exemplo.aircraftmanagement.application;

import eapli.exemplo.aircraftmanagement.domain.*;
import eapli.exemplo.aircraftmanagement.repositories.AircraftModelRepository;
import eapli.exemplo.aircraftmanagement.repositories.AircraftRepository;
import eapli.exemplo.airportmanagement.domain.CountryCode;
import eapli.exemplo.companymanagement.domain.AirTransportCompany;
import eapli.exemplo.companymanagement.repositories.AirTransportCompanyRepository;
import eapli.exemplo.infrastructure.persistence.PersistenceContext;
import eapli.exemplo.usermanagement.domain.AlSafeRoles;
import eapli.framework.application.UseCaseController;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;

import java.util.Set;

@UseCaseController
public class AddAircraftController {

    private final AuthorizationService authz;
    private final AircraftRepository aircraftRepo;
    private final AircraftModelRepository modelRepo;
    private final AirTransportCompanyRepository companyRepo;

    public AddAircraftController() {
        this.authz = AuthzRegistry.authorizationService();
        this.aircraftRepo = PersistenceContext.repositories().aircrafts();
        this.modelRepo = PersistenceContext.repositories().aircraftModels();
        this.companyRepo = PersistenceContext.repositories().companies();
    }

    public AddAircraftController(AuthorizationService authz, AircraftRepository aircraftRepo,
                                 AircraftModelRepository modelRepo, AirTransportCompanyRepository companyRepo) {
        this.authz = authz;
        this.aircraftRepo = aircraftRepo;
        this.modelRepo = modelRepo;
        this.companyRepo = companyRepo;
    }

    /**
     * Returns the certified engines for a given model ID to help the UI.
     */
    public Set<String> getCertifiedEnginesForModel(Long modelId) {
        return modelRepo.ofIdentity(modelId)
                .map(AircraftModel::certifiedEngines)
                .orElseThrow(() -> new IllegalArgumentException("Model not found."));
    }

    public Aircraft addAircraft(String regNumber, Long modelId, String companyIata, String engine,
                                int firstClass, int businessClass, int economyClass, String countryStr) {

        authz.ensureAuthenticatedUserHasAnyOf(AlSafeRoles.ADMIN, AlSafeRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR);

        AircraftModel model = modelRepo.ofIdentity(modelId)
                .orElseThrow(() -> new IllegalArgumentException("Aircraft Model not found with ID: " + modelId));

        if (!model.isEngineCertified(engine)) {
            throw new IllegalArgumentException("The engine '" + engine + "' is not certified for this model. Certified engines are: " + model.certifiedEngines());
        }

        // Using the first company for simplicity, or find by IATA if implemented
        AirTransportCompany company = companyRepo.findAll().iterator().hasNext()
                ? companyRepo.findAll().iterator().next()
                : null;
        if (company == null) {
            throw new IllegalArgumentException("No Air Transport Company found. Please register a Company (Option 5) before adding Aircrafts.");
        }

        Aircraft aircraft = new Aircraft(new AircraftRegistration(regNumber), model, company, engine,
                firstClass, businessClass, economyClass, new CountryCode(countryStr),
                OperationalStatus.ACTIVE);

        return aircraftRepo.save(aircraft);
    }
}