package eapli.exemplo.flightmanagement.application;

import eapli.exemplo.aircraftmanagement.domain.Aircraft;
import eapli.exemplo.aircraftmanagement.domain.AircraftRegistration;
import eapli.exemplo.aircraftmanagement.domain.OperationalStatus;
import eapli.exemplo.aircraftmanagement.repositories.AircraftRepository;
import eapli.exemplo.flightmanagement.domain.Flight;
import eapli.exemplo.flightmanagement.repositories.FlightRepository;
import eapli.exemplo.flightplanmanagement.domain.FlightRoute;
import eapli.exemplo.infrastructure.persistence.PersistenceContext;
import eapli.exemplo.usermanagement.domain.AlSafeRoles;
import eapli.framework.application.UseCaseController;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@UseCaseController
public class CreateFlightController {

    private final AuthorizationService authz;
    private final AircraftRepository aircraftRepository;
    private final FlightRepository flightRepository;

    public CreateFlightController() {
        this.authz = AuthzRegistry.authorizationService();
        this.aircraftRepository = PersistenceContext.repositories().aircrafts();
        this.flightRepository = PersistenceContext.repositories().flights();
    }

    public CreateFlightController(final AuthorizationService authz,
                                  final AircraftRepository aircraftRepository,
                                  final FlightRepository flightRepository) {
        this.authz = authz;
        this.aircraftRepository = aircraftRepository;
        this.flightRepository = flightRepository;
    }

    public Iterable<Aircraft> assignableAircraft() {
        authz.ensureAuthenticatedUserHasAnyOf(
                AlSafeRoles.ADMIN, AlSafeRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR);

        final List<Aircraft> assignable = new ArrayList<>();
        for (final Aircraft aircraft : aircraftRepository.findAll()) {
            if (aircraft.status() != OperationalStatus.RETIRED) {
                assignable.add(aircraft);
            }
        }
        return assignable;
    }

    public Flight createFlight(final AircraftRegistration registration, final FlightRoute route, final LocalDateTime scheduledDeparture) {
        authz.ensureAuthenticatedUserHasAnyOf(
                AlSafeRoles.ADMIN, AlSafeRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR);

        final Aircraft aircraft = aircraftRepository.ofIdentity(registration)
                .orElseThrow(() -> new IllegalArgumentException("Aircraft not found: " + registration));

        final Flight flight = new Flight(aircraft, route, scheduledDeparture);
        return flightRepository.save(flight);
    }
}
