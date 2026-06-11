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
