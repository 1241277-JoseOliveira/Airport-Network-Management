package eapli.exemplo.flightplanmanagement.application;

import eapli.exemplo.flightplanmanagement.domain.FlightPlan;
import eapli.exemplo.flightplanmanagement.domain.FlightPlanStatus;
import eapli.exemplo.flightplanmanagement.domain.SimulationResult;
import eapli.exemplo.flightplanmanagement.repositories.FlightPlanRepository;
import eapli.exemplo.infrastructure.persistence.PersistenceContext;
import eapli.exemplo.usermanagement.domain.AlSafeRoles;
import eapli.framework.application.UseCaseController;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@UseCaseController
public class ValidateFlightPlanController {

    private final FlightPlanRepository flightPlanRepository;
    private final CSimulatorService cSimulatorService;
    private final AuthorizationService authorizationService;

    public ValidateFlightPlanController() {
        this.flightPlanRepository = PersistenceContext.repositories().flightPlans();
        this.cSimulatorService = new CSimulatorService();
        this.authorizationService = AuthzRegistry.authorizationService();
    }

    public Iterable<FlightPlan> listDraftFlightPlans() {
        authorizationService.ensureAuthenticatedUserHasAnyOf(AlSafeRoles.PILOT);

        List<FlightPlan> draftPlans = new ArrayList<>();
        for (FlightPlan plan : flightPlanRepository.findAll()) {
            if (plan.status() == FlightPlanStatus.DRAFT) {
                draftPlans.add(plan);
            }
        }
        return draftPlans;
    }

    public SimulationResult validateFlightPlan(FlightPlan flightPlan) throws IOException, InterruptedException {
        authorizationService.ensureAuthenticatedUserHasAnyOf(AlSafeRoles.PILOT);

        if (flightPlan.status() != FlightPlanStatus.DRAFT) {
            throw new IllegalStateException("Only DRAFT flight plans can be validated.");
        }

        SimulationResult result = cSimulatorService.simulate(flightPlan);

        if (result.passed()) {
            flightPlan.markAsValidated();
            flightPlanRepository.save(flightPlan);
        }

        return result;
    }
}
