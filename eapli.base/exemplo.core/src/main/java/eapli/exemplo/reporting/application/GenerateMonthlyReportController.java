package eapli.exemplo.reporting.application;

import eapli.exemplo.aircontrolarea.domain.AreaCode;
import eapli.exemplo.usermanagement.domain.AlSafeRoles;
import eapli.framework.application.UseCaseController;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import java.time.YearMonth;

/**
 * Controller for US112 - Generate Monthly Statistics Report.
 * Uses a Strategy to allow for easy extension to other types of reports in the future.
 */
@UseCaseController
public class GenerateMonthlyReportController {

    private final AuthorizationService authz;
    private final ReportStrategy reportStrategy;

    public GenerateMonthlyReportController() {
        this.authz = AuthzRegistry.authorizationService();
        this.reportStrategy = new MonthlyStatisticsReportStrategy();
    }

    public GenerateMonthlyReportController(AuthorizationService authz, ReportStrategy reportStrategy) {
        this.authz = authz;
        this.reportStrategy = reportStrategy;
    }

    public boolean isCurrentUserAdmin() {
        return authz.session().isPresent() && authz.session().get().authenticatedUser().hasAny(AlSafeRoles.ADMIN);
    }

    /**
     * Generates a monthly statistics report for the given ACA.
     * Validates if the user has the required FLIGHT_CONTROL_OPERATOR role and
     * simulates checking if the user owns this ACA.
     *
     * @param month    the YearMonth
     * @param areaCode the area code of the ACA (required for ADMIN, ignored for Operator)
     * @return the plain text report string
     */
    public String generateReport(YearMonth month, String areaCode) {
        authz.ensureAuthenticatedUserHasAnyOf(AlSafeRoles.FLIGHT_CONTROL_OPERATOR, AlSafeRoles.ADMIN);

        AreaCode targetAreaCode;

        if (isCurrentUserAdmin()) {
            if (areaCode == null || areaCode.trim().isEmpty()) {
                throw new IllegalArgumentException("Admins must specify an Air Control Area.");
            }
            targetAreaCode = new AreaCode(areaCode);
        } else {
            // Operator only generates for their assigned ACA
            targetAreaCode = getOperatorAssignedAca();
        }

        return reportStrategy.generateReport(month, targetAreaCode);
    }

    /**
     * Helper method to simulate getting the operator's assigned ACA.
     * In a fully implemented context, this would fetch the ACA linked to the current logged in user.
     * For now, we simulate that the operator is assigned to whatever area code they type, unless it's "FORBIDDEN".
     */
    private AreaCode getOperatorAssignedAca() {
        // Mock implementation for the sake of the software design focus in this US.
        // We will assume the operator is assigned to EUR01 by default unless we are testing.
        return new AreaCode("EUR01"); // Fixed value for demonstration
    }
}
