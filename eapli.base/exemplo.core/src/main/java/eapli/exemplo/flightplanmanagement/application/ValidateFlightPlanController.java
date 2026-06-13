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
import java.util.Map;
import java.util.TreeMap;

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

    public Map<String, List<FlightPlan>> groupDraftFlightPlansByConcurrency() {
        authorizationService.ensureAuthenticatedUserHasAnyOf(AlSafeRoles.PILOT);

        List<FlightPlan> draftPlans = new ArrayList<>();
        for (FlightPlan plan : flightPlanRepository.findAll()) {
            if (plan.status() == FlightPlanStatus.DRAFT) {
                draftPlans.add(plan);
            }
        }

        Map<String, List<FlightPlan>> blocks = new TreeMap<>();
        for (FlightPlan plan : draftPlans) {
            if (!plan.legs().isEmpty()) {
                java.time.LocalDate date = plan.legs().get(0).departure().dateTime().toLocalDate();
                int hour = plan.legs().get(0).departure().dateTime().getHour();
                String shift = hour < 12 ? "Manha (00:00 - 11:59)" : (hour < 18 ? "Tarde (12:00 - 17:59)" : "Noite (18:00 - 23:59)");
                String blockName = date.toString() + " - " + shift;
                blocks.computeIfAbsent(blockName, k -> new ArrayList<>()).add(plan);
            }
        }
        return blocks;
    }

    public SimulationResult validateFlightPlansBatch(List<FlightPlan> flightPlans) throws IOException, InterruptedException {
        authorizationService.ensureAuthenticatedUserHasAnyOf(AlSafeRoles.PILOT);

        for (FlightPlan plan : flightPlans) {
            if (plan.status() != FlightPlanStatus.DRAFT) {
                throw new IllegalStateException("Only DRAFT flight plans can be validated: " + plan.flightDesignator().value());
            }
        }

        SimulationResult result = cSimulatorService.simulateBatch(flightPlans);

        if (result.passed()) {
            for (FlightPlan plan : flightPlans) {
                plan.markAsValidated();
                flightPlanRepository.save(plan);
            }
        }

        return result;
    }
}
