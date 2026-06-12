package eapli.exemplo.reporting.dto;

/**
 * Data Transfer Object containing the aggregated statistics for a given month and Air Control Area.
 * Used strictly for reporting purposes to avoid returning domain entities to the Presentation layer.
 */
public class MonthlyStatsDTO {

    public final int year;
    public final int month;
    public final String areaCode;
    public final long totalControlledFlights;
    public final long totalFlightPlans;

    public MonthlyStatsDTO(int year, int month, String areaCode, long totalControlledFlights, long totalFlightPlans) {
        this.year = year;
        this.month = month;
        this.areaCode = areaCode;
        this.totalControlledFlights = totalControlledFlights;
        this.totalFlightPlans = totalFlightPlans;
    }
}
