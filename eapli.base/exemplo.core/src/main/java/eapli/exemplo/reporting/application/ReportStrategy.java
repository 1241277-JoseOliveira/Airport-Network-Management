package eapli.exemplo.reporting.application;

import eapli.exemplo.aircontrolarea.domain.AreaCode;
import java.time.YearMonth;

/**
 * Strategy pattern interface for generating different types of reports.
 */
public interface ReportStrategy {

    /**
     * Generates a report in a plain text string format.
     *
     * @param month    the year and month for the report
     * @param areaCode the area code the operator belongs to
     * @param operatorUsername the username of the operator requesting the report
     * @return the generated plain text report
     */
    String generateReport(YearMonth month, AreaCode areaCode, String operatorUsername);
}
