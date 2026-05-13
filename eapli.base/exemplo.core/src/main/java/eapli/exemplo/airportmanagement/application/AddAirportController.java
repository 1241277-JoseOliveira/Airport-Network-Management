package eapli.exemplo.airportmanagement.application;

import eapli.exemplo.airportmanagement.domain.*;
import eapli.exemplo.airportmanagement.repositories.AirportRepository;
import eapli.exemplo.aircontrolarea.domain.AirControlArea;
import eapli.exemplo.aircontrolarea.repositories.AirControlAreaRepository;
import eapli.exemplo.infrastructure.persistence.PersistenceContext;
import eapli.exemplo.usermanagement.domain.AlSafeRoles;
import eapli.framework.application.UseCaseController;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;

@UseCaseController
public class AddAirportController {

    private final AuthorizationService authz = AuthzRegistry.authorizationService();
    private final AirportRepository repository = PersistenceContext.repositories().airports();
    private final AirControlAreaRepository airControlAreaRepository = PersistenceContext.repositories().airControlAreas();

    public Iterable<AirControlArea> airControlAreas() {
        return airControlAreaRepository.findAll();
    }

    public Airport addAirport(String iata, String icao, String locationName, String town,
                              String country, double lat, double lon,
                              double elevation, AirControlArea airControlArea) {

        authz.ensureAuthenticatedUserHasAnyOf(AlSafeRoles.BACKOFFICE_OPERATOR, AlSafeRoles.POWER_USER);

        // Builder validation and creation
        final Airport newAirport = new AirportBuilder()
                .withIataCode(iata)
                .withIcaoCode(icao)
                .withLocation(locationName, town, country)
                .withCoordinates(lat, lon)
                .withElevation(elevation)
                .withAreaCode(airControlArea.areaCode())
                .build();

        // Persiste
        return repository.save(newAirport);
    }
}