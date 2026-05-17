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

    private final AuthorizationService authz;
    private final AirportRepository repository;
    private final AirControlAreaRepository airControlAreaRepository;

    public AddAirportController() {
        this.authz = AuthzRegistry.authorizationService();
        this.repository = PersistenceContext.repositories().airports();
        this.airControlAreaRepository = PersistenceContext.repositories().airControlAreas();
    }

    public AddAirportController(final AuthorizationService authz,
                              final AirportRepository repository,
                              final AirControlAreaRepository airControlAreaRepository) {
        this.authz = authz;
        this.repository = repository;
        this.airControlAreaRepository = airControlAreaRepository;
    }

    public Iterable<AirControlArea> airControlAreas() {
        return airControlAreaRepository.findAll();
    }

    public Airport addAirport(String iata, String icao, String locationName, String town,
                              String country, double lat, double lon,
                              double elevation, AirControlArea airControlArea) {

        authz.ensureAuthenticatedUserHasAnyOf(AlSafeRoles.BACKOFFICE_OPERATOR, AlSafeRoles.POWER_USER);

        final Coordinates coordinates = new Coordinates(lat, lon);
        if (!airControlArea.containsCoordinates(coordinates)) {
            throw new IllegalArgumentException(
                    "As coordenadas do aeroporto não pertencem à Área de Controlo Aéreo selecionada.");
        }

        // Builder validation and creation
        final Airport newAirport = new AirportBuilder()
                .withIataCode(iata)
                .withIcaoCode(icao)
                .withLocation(locationName, town, country)
                .withCoordinates(coordinates)
                .withElevation(elevation)
                .withAreaCode(airControlArea.areaCode())
                .build();

        // Persiste
        return repository.save(newAirport);
    }
}