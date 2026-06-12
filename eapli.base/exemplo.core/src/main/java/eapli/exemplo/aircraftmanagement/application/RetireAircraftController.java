package eapli.exemplo.aircraftmanagement.application;

import eapli.exemplo.aircraftmanagement.domain.Aircraft;
import eapli.exemplo.aircraftmanagement.domain.AircraftRegistration;
import eapli.exemplo.aircraftmanagement.domain.OperationalStatus;
import eapli.exemplo.aircraftmanagement.repositories.AircraftRepository;
import eapli.exemplo.flightmanagement.repositories.FlightRepository;
import eapli.exemplo.flightplanmanagement.repositories.FlightPlanRepository;
import eapli.exemplo.infrastructure.persistence.PersistenceContext;
import eapli.exemplo.usermanagement.domain.AlSafeRoles;
import eapli.framework.application.UseCaseController;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;

import java.util.ArrayList;
import java.util.List;

@UseCaseController
public class RetireAircraftController {

    private final AuthorizationService authz;
    private final AircraftRepository aircraftRepository;
    private final FlightRepository flightRepository;
    private final FlightPlanRepository flightPlanRepository;

    public RetireAircraftController() {
        this.authz = AuthzRegistry.authorizationService();
        this.aircraftRepository = PersistenceContext.repositories().aircrafts();
        this.flightRepository = PersistenceContext.repositories().flights();
        this.flightPlanRepository = PersistenceContext.repositories().flightPlans();
    }

    public RetireAircraftController(final AuthorizationService authz,
                                    final AircraftRepository aircraftRepository,
                                    final FlightRepository flightRepository,
                                    final FlightPlanRepository flightPlanRepository) {
        this.authz = authz;
        this.aircraftRepository = aircraftRepository;
        this.flightRepository = flightRepository;
        this.flightPlanRepository = flightPlanRepository;
    }

    public Iterable<Aircraft> activeFleet() {
        authz.ensureAuthenticatedUserHasAnyOf(
                AlSafeRoles.ADMIN, AlSafeRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR);

        final List<Aircraft> active = new ArrayList<>();
        for (final Aircraft aircraft : aircraftRepository.findAll()) {
            if (aircraft.status() != OperationalStatus.RETIRED) {
                active.add(aircraft);
            }
        }
        return active;
    }

    public Aircraft retireAircraft(final AircraftRegistration registration) {
        authz.ensureAuthenticatedUserHasAnyOf(
                AlSafeRoles.ADMIN, AlSafeRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR);

        final Aircraft aircraft = aircraftRepository.ofIdentity(registration)
                .orElseThrow(() -> new IllegalArgumentException("Aircraft not found: " + registration));

        if (flightRepository.existsPendingFlightsForAircraft(aircraft)) {
            throw new IllegalStateException(
                    "It is not possible to retire an aircraft that has pending flights registered in the system.");
        }
        
        if (flightPlanRepository.existsPendingFlightPlansForAircraft(registration)) {
            throw new IllegalStateException(
                    "It is not possible to retire an aircraft that has pending flight plans registered in the system.");
        }

        aircraft.retire();
        return aircraftRepository.save(aircraft);
    }
}
