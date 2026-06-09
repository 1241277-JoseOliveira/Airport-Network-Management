package eapli.exemplo.companymanagement.application;

import eapli.exemplo.aircraftmanagement.domain.Aircraft;
import eapli.exemplo.aircraftmanagement.repositories.AircraftRepository;
import eapli.exemplo.companymanagement.domain.AirTransportCompany;
import eapli.exemplo.companymanagement.domain.IataCode;
import eapli.exemplo.companymanagement.repositories.AirTransportCompanyRepository;
import eapli.exemplo.infrastructure.persistence.PersistenceContext;
import eapli.exemplo.usermanagement.domain.AlSafeRoles;
import eapli.framework.application.UseCaseController;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;

import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@UseCaseController
public class ListCompanyFleetController {
    private final AuthorizationService authz;
    private final AircraftRepository aircraftRepo;
    private final AirTransportCompanyRepository companyRepo;

    public ListCompanyFleetController() {
        this.authz = AuthzRegistry.authorizationService();
        this.aircraftRepo = PersistenceContext.repositories().aircrafts();
        this.companyRepo = PersistenceContext.repositories().companies();
    }

    public ListCompanyFleetController(AuthorizationService authz, AircraftRepository aircraftRepo, AirTransportCompanyRepository companyRepo) {
        this.authz = authz;
        this.aircraftRepo = aircraftRepo;
        this.companyRepo = companyRepo;
    }

    public Map.Entry<String, List<Aircraft>> ListCompanyFleet(IataCode iataCode) {
        return ListCompanyFleet(iataCode, 0, null);
    }

    public Map.Entry<String, List<Aircraft>> ListCompanyFleet(IataCode iataCode, int type, Object compare)
    {
        authz.ensureAuthenticatedUserHasAnyOf(AlSafeRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR);
        List<Aircraft> fleet = new ArrayList<>();

        AirTransportCompany company = companyRepo.ofIdentity(iataCode)
                .orElseThrow(() -> new IllegalArgumentException("Company of code " + iataCode.toString() + " does not exist!"));

        Iterable<Aircraft> aircrafts = aircraftRepo.findAll();
        List<Aircraft> allAircrafts = new ArrayList<>();
        aircrafts.forEach(allAircrafts::add);

        if(allAircrafts.isEmpty())
            return new AbstractMap.SimpleEntry<>("There are no aircrafts of that company on the fleet!", fleet);

        for(Aircraft aircraft : aircrafts)
        {
            if(aircraft.company().sameAs(company))
            {
                boolean add = switch (type) {
                    case 1 -> aircraft.model().sameAs(compare);
                    case 2 -> aircraft.model().manufacturer().equalsIgnoreCase((String)compare);
                    case 3 -> aircraft.model().maxPassengerCapacity() == (int) compare;
                    default -> true;
                };

                if(add)
                    fleet.add(aircraft);
            }
        }

        return new AbstractMap.SimpleEntry<>("Listing fleet...", fleet);
    }
}
