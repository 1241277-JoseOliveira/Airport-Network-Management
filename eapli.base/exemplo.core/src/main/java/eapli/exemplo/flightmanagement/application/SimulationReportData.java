package eapli.exemplo.flightmanagement.application;

import java.util.ArrayList;
import java.util.List;

public class SimulationReportData {

    private int numFlights;
    private double timestep;
    private int violationsCount;
    private String validationResult;
    
    private List<FlightStatusDTO> flights = new ArrayList<>();
    private List<ViolationEventDTO> violations = new ArrayList<>();

    public int getNumFlights() { return numFlights; }
    public void setNumFlights(int numFlights) { this.numFlights = numFlights; }

    public double getTimestep() { return timestep; }
    public void setTimestep(double timestep) { this.timestep = timestep; }

    public int getViolationsCount() { return violationsCount; }
    public void setViolationsCount(int violationsCount) { this.violationsCount = violationsCount; }

    public String getValidationResult() { return validationResult; }
    public void setValidationResult(String validationResult) { this.validationResult = validationResult; }

    public List<FlightStatusDTO> getFlights() { return flights; }
    public List<ViolationEventDTO> getViolations() { return violations; }

    public static class FlightStatusDTO {
        private int flightId;
        private String status;
        private double remainingFuel;
        private double simulatedTime;
        private double finalLatitude;
        private double finalLongitude;
        private double finalAltitude;
        private int steps;
        private double distanceKm;

        public int getFlightId() { return flightId; }
        public void setFlightId(int flightId) { this.flightId = flightId; }
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
        public double getRemainingFuel() { return remainingFuel; }
        public void setRemainingFuel(double remainingFuel) { this.remainingFuel = remainingFuel; }
        public double getSimulatedTime() { return simulatedTime; }
        public void setSimulatedTime(double simulatedTime) { this.simulatedTime = simulatedTime; }
        public double getFinalLatitude() { return finalLatitude; }
        public void setFinalLatitude(double finalLatitude) { this.finalLatitude = finalLatitude; }
        public double getFinalLongitude() { return finalLongitude; }
        public void setFinalLongitude(double finalLongitude) { this.finalLongitude = finalLongitude; }
        public double getFinalAltitude() { return finalAltitude; }
        public void setFinalAltitude(double finalAltitude) { this.finalAltitude = finalAltitude; }
        public int getSteps() { return steps; }
        public void setSteps(int steps) { this.steps = steps; }
        public double getDistanceKm() { return distanceKm; }
        public void setDistanceKm(double distanceKm) { this.distanceKm = distanceKm; }
    }

    public static class ViolationEventDTO {
        private int index;
        private double timestampSeconds;
        private int timestep;
        private int flightIdA;
        private int flightIdB;
        private double distanceM;
        
        private double latA, lonA, altA, velA;
        private double latB, lonB, altB, velB;

        public int getIndex() { return index; }
        public void setIndex(int index) { this.index = index; }
        public double getTimestampSeconds() { return timestampSeconds; }
        public void setTimestampSeconds(double timestampSeconds) { this.timestampSeconds = timestampSeconds; }
        public int getTimestep() { return timestep; }
        public void setTimestep(int timestep) { this.timestep = timestep; }
        public int getFlightIdA() { return flightIdA; }
        public void setFlightIdA(int flightIdA) { this.flightIdA = flightIdA; }
        public int getFlightIdB() { return flightIdB; }
        public void setFlightIdB(int flightIdB) { this.flightIdB = flightIdB; }
        public double getDistanceM() { return distanceM; }
        public void setDistanceM(double distanceM) { this.distanceM = distanceM; }

        public double getLatA() { return latA; }
        public void setLatA(double latA) { this.latA = latA; }
        public double getLonA() { return lonA; }
        public void setLonA(double lonA) { this.lonA = lonA; }
        public double getAltA() { return altA; }
        public void setAltA(double altA) { this.altA = altA; }
        public double getVelA() { return velA; }
        public void setVelA(double velA) { this.velA = velA; }

        public double getLatB() { return latB; }
        public void setLatB(double latB) { this.latB = latB; }
        public double getLonB() { return lonB; }
        public void setLonB(double lonB) { this.lonB = lonB; }
        public double getAltB() { return altB; }
        public void setAltB(double altB) { this.altB = altB; }
        public double getVelB() { return velB; }
        public void setVelB(double velB) { this.velB = velB; }
    }
}
