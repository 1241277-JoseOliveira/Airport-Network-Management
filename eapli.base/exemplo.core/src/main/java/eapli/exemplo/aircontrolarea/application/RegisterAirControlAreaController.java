package eapli.exemplo.aircontrolarea.application;

import eapli.exemplo.aircontrolarea.domain.AirControlArea;
import eapli.exemplo.aircontrolarea.domain.AreaCode;
import eapli.exemplo.aircontrolarea.domain.FuelCapacity;
import eapli.exemplo.aircontrolarea.repositories.AirControlAreaRepository;
import eapli.exemplo.airportmanagement.domain.Coordinates;
import eapli.exemplo.infrastructure.persistence.PersistenceContext;
import eapli.exemplo.usermanagement.domain.AlSafeRoles;
import eapli.framework.application.UseCaseController;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;

import java.util.List;

/**
 * Controller da camada de aplicação para o caso de uso US050 —
 * Registar uma Air Control Area.
 */
@UseCaseController
public class RegisterAirControlAreaController {

    private final AuthorizationService authz = AuthzRegistry.authorizationService();
    private final AirControlAreaRepository repository =
            PersistenceContext.repositories().airControlAreas();

    /**
     * Regista uma nova Air Control Area no sistema.
     *
     * @param code        o código da área (ex: EUR01)
     * @param vertices    a lista de coordenadas dos vértices da fronteira
     * @param fuelLitres  a reserva mínima de combustível em litros
     * @return a entidade AirControlArea persistida
     */
    public AirControlArea registerAirControlArea(final String code,
                                                  final List<Coordinates> vertices,
                                                  final double fuelLitres) {

        authz.ensureAuthenticatedUserHasAnyOf(AlSafeRoles.BACKOFFICE_OPERATOR, AlSafeRoles.POWER_USER);

        final AreaCode areaCode = new AreaCode(code);
        final FuelCapacity fuelCapacity = new FuelCapacity(fuelLitres);
        final AirControlArea area = new AirControlArea(areaCode, vertices, fuelCapacity);

        return repository.save(area);
    }
}
