package eapli.exemplo.reporting.application;

import eapli.exemplo.aircontrolarea.domain.AreaCode;
import eapli.exemplo.collaboratormanagement.domain.Collaborator;
import eapli.exemplo.collaboratormanagement.repositories.CollaboratorRepository;
import eapli.exemplo.infrastructure.persistence.PersistenceContext;
import eapli.exemplo.usermanagement.domain.AlSafeRoles;
import eapli.framework.application.UseCaseController;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import eapli.framework.infrastructure.authz.application.UserSession;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;

import java.time.YearMonth;
import java.util.Optional;

/**
 * Controller for US112 - Generate Monthly Statistics Report.
 * Uses a Strategy to allow for easy extension to other types of reports in the future.
 */
@UseCaseController
public class GenerateMonthlyReportController {

    private final AuthorizationService authz;
    private final ReportStrategy reportStrategy;
    private final CollaboratorRepository collaboratorRepository;

    public GenerateMonthlyReportController() {
        this.authz = AuthzRegistry.authorizationService();
        this.reportStrategy = new MonthlyStatisticsReportStrategy();
        this.collaboratorRepository = PersistenceContext.repositories().collaborators();
    }

    public GenerateMonthlyReportController(AuthorizationService authz, ReportStrategy reportStrategy, CollaboratorRepository collaboratorRepository) {
        this.authz = authz;
        this.reportStrategy = reportStrategy;
        this.collaboratorRepository = collaboratorRepository;
    }

    /**
     * Generates a monthly statistics report for the given ACA.
     * Validates if the user has the required FLIGHT_CONTROL_OPERATOR role and
     * checks if the user is assigned to the specified ACA.
     *
     * @param month    the YearMonth
     * @param areaCode the area code of the ACA
     * @return the plain text report string
     */
    public String generateReport(YearMonth month, String areaCode) {
        authz.ensureAuthenticatedUserHasAnyOf(AlSafeRoles.FLIGHT_CONTROL_OPERATOR);

        if (areaCode == null || areaCode.trim().isEmpty()) {
            throw new IllegalArgumentException("Must specify an Air Control Area.");
        }

        AreaCode assignedAca = getOperatorAssignedAca();
        if (!assignedAca.toString().equals(areaCode)) {
            throw new IllegalArgumentException("Operator is not assigned to the specified Air Control Area.");
        }

        AreaCode targetAreaCode = new AreaCode(areaCode);
        String operatorUsername = authz.session().get().authenticatedUser().username().toString();

        return reportStrategy.generateReport(month, targetAreaCode, operatorUsername);
    }

    /**
     * Obtains the operator's assigned ACA from the active Collaborator linked to the logged-in SystemUser.
     */
    private AreaCode getOperatorAssignedAca() {
        UserSession session = authz.session().orElseThrow(() -> new IllegalStateException("No authenticated user."));
        SystemUser user = session.authenticatedUser();
        
        Optional<Collaborator> colabOpt = collaboratorRepository.findByUsername(user.username().toString());
        if (colabOpt.isEmpty()) {
            throw new IllegalStateException("The logged in user is not associated with an active Collaborator.");
        }
        
        Collaborator fco = colabOpt.get();
        return new AreaCode(fco.customerReferenceId());
    }
}
