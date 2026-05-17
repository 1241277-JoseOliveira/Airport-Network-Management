package eapli.exemplo.companymanagement.application;

import eapli.exemplo.companymanagement.domain.AirTransportCompany;
import eapli.exemplo.companymanagement.domain.IataCode;
import eapli.exemplo.companymanagement.domain.IcaoCode;
import eapli.exemplo.companymanagement.repositories.AirTransportCompanyRepository;
import eapli.exemplo.infrastructure.persistence.PersistenceContext;
import eapli.exemplo.usermanagement.domain.AlSafeRoles;
import eapli.framework.application.UseCaseController;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;

/**
 * Controller for US060 – "Register an air transport company".
 */
@UseCaseController
public class RegisterAirTransportCompanyController {

    private final AuthorizationService authz;
    private final AirTransportCompanyRepository repo;

    public RegisterAirTransportCompanyController() {
        this(AuthzRegistry.authorizationService(), PersistenceContext.repositories().companies());
    }

    RegisterAirTransportCompanyController(final AuthorizationService authz, final AirTransportCompanyRepository repo) {
        this.authz = authz;
        this.repo = repo;
    }

    public AirTransportCompany registerCompany(final String designation, final String iata, final String icao) {
        authz.ensureAuthenticatedUserHasAnyOf(AlSafeRoles.BACKOFFICE_OPERATOR, AlSafeRoles.POWER_USER);
        
        final IataCode iataCode = new IataCode(iata);
        final IcaoCode icaoCode = new IcaoCode(icao);
        
        if (repo.containsOfIdentity(iataCode)) {
            throw new IllegalArgumentException("An Air Transport Company with the IATA code '" + iata + "' already exists.");
        }
        
        for (AirTransportCompany existing : repo.findAll()) {
            if (existing.icaoCode().equals(icaoCode)) {
                throw new IllegalArgumentException("An Air Transport Company with the ICAO code '" + icao + "' already exists.");
            }
        }
        
        final AirTransportCompany newCompany = new AirTransportCompany(iataCode, icaoCode, designation);
        
        return repo.save(newCompany);
    }
}
