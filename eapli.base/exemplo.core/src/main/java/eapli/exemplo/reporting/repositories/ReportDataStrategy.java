package eapli.exemplo.reporting.repositories;

import eapli.exemplo.aircontrolarea.domain.AreaCode;
import java.time.YearMonth;

public interface ReportDataStrategy<T> {
    T collectData(int year, int month, String areaCode);
}
