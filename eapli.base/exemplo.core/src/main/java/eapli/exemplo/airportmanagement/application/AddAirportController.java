package eapli.exemplo.airportmanagement.application;

import eapli.exemplo.airportmanagement.domain.*;
import eapli.exemplo.airportmanagement.repositories.AirportRepository;
import eapli.exemplo.infrastructure.persistence.PersistenceContext;
import eapli.exemplo.usermanagement.domain.AlSafeRoles;
import eapli.framework.application.UseCaseController;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;

@UseCaseController
public class AddAirportController {

    private final AuthorizationService authz = AuthzRegistry.authorizationService();
    private final AirportRepository repository = PersistenceContext.repositories().airports();

    public Airport addAirport(String iata, String icao, String locationName, String town,
                              String country, double lat, double lon,
                              double elevation, String areaCode) {

        authz.ensureAuthenticatedUserHasAnyOf(AlSafeRoles.BACKOFFICE_OPERATOR, AlSafeRoles.POWER_USER);

        // Constrói os Value Objects
        IataCode iataCode = new IataCode(iata);
        IcaoCode icaoCode = new IcaoCode(icao);
        CountryCode cCode = new CountryCode(country);
        AirportLocation location = new AirportLocation(locationName, town, cCode);
        Coordinates coords = new Coordinates(lat, lon);

        // TODO: Validar que a AirControlArea com este areaCode existe (depende da US050)
        // Quando a US050 estiver implementada, adicionar:
        // AirControlAreaRepository areaRepo = PersistenceContext.repositories().airControlAreas();
        // if (areaRepo.ofIdentity(new AreaCode(areaCode)).isEmpty()) {
        //     throw new IllegalArgumentException("Air Control Area não encontrada: " + areaCode);
        // }

        // Cria a entidade
        Airport newAirport = new Airport(iataCode, icaoCode, location, coords, elevation, areaCode);

        // Persiste
        return repository.save(newAirport);
    }
}