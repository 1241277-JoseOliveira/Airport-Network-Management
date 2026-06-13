package eapli.exemplo.reporting.dto;

public class MonthlyStatsDTO {

    private int year;
    private int month;
    private String areaCode;

    // Flight counts
    private long totalFlights;
    private long scheduledFlights;
    private long completedFlights;
    private long cancelledFlights;
    private long pendingFlights;

    // Flight plan counts
    private long totalFlightPlans;
    private long draftFlightPlans;
    private long approvedFlightPlans;

    // Aircraft diversity
    private long distinctAircraftOperated;

    public MonthlyStatsDTO() {
    }

    public MonthlyStatsDTO(int year, int month, String areaCode, long totalFlights, long scheduledFlights, 
                           long completedFlights, long cancelledFlights, long pendingFlights, 
                           long totalFlightPlans, long draftFlightPlans, long approvedFlightPlans, 
                           long distinctAircraftOperated) {
        this.year = year;
        this.month = month;
        this.areaCode = areaCode;
        this.totalFlights = totalFlights;
        this.scheduledFlights = scheduledFlights;
        this.completedFlights = completedFlights;
        this.cancelledFlights = cancelledFlights;
        this.pendingFlights = pendingFlights;
        this.totalFlightPlans = totalFlightPlans;
        this.draftFlightPlans = draftFlightPlans;
        this.approvedFlightPlans = approvedFlightPlans;
        this.distinctAircraftOperated = distinctAircraftOperated;
    }

    public int getYear() { return year; }
    public void setYear(int year) { this.year = year; }

    public int getMonth() { return month; }
    public void setMonth(int month) { this.month = month; }

    public String getAreaCode() { return areaCode; }
    public void setAreaCode(String areaCode) { this.areaCode = areaCode; }

    public long getTotalFlights() { return totalFlights; }
    public void setTotalFlights(long totalFlights) { this.totalFlights = totalFlights; }

    public long getScheduledFlights() { return scheduledFlights; }
    public void setScheduledFlights(long scheduledFlights) { this.scheduledFlights = scheduledFlights; }

    public long getCompletedFlights() { return completedFlights; }
    public void setCompletedFlights(long completedFlights) { this.completedFlights = completedFlights; }

    public long getCancelledFlights() { return cancelledFlights; }
    public void setCancelledFlights(long cancelledFlights) { this.cancelledFlights = cancelledFlights; }

    public long getPendingFlights() { return pendingFlights; }
    public void setPendingFlights(long pendingFlights) { this.pendingFlights = pendingFlights; }

    public long getTotalFlightPlans() { return totalFlightPlans; }
    public void setTotalFlightPlans(long totalFlightPlans) { this.totalFlightPlans = totalFlightPlans; }

    public long getDraftFlightPlans() { return draftFlightPlans; }
    public void setDraftFlightPlans(long draftFlightPlans) { this.draftFlightPlans = draftFlightPlans; }

    public long getApprovedFlightPlans() { return approvedFlightPlans; }
    public void setApprovedFlightPlans(long approvedFlightPlans) { this.approvedFlightPlans = approvedFlightPlans; }

    public long getDistinctAircraftOperated() { return distinctAircraftOperated; }
    public void setDistinctAircraftOperated(long distinctAircraftOperated) { this.distinctAircraftOperated = distinctAircraftOperated; }
}
