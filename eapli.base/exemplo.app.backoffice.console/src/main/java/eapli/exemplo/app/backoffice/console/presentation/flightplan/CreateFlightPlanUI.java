package eapli.exemplo.app.backoffice.console.presentation.flightplan;

import eapli.exemplo.flightplanmanagement.application.CreateFlightPlanController;
import eapli.exemplo.flightplanmanagement.domain.*;
import eapli.exemplo.airportmanagement.domain.*;
import eapli.framework.io.util.Console;
import eapli.framework.presentation.console.AbstractUI;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public class CreateFlightPlanUI extends AbstractUI {

    private final CreateFlightPlanController theController = new CreateFlightPlanController();

    @Override
    protected boolean doShow() {
        System.out.println("== Create Flight Plan ==");

        try {
            // Passo A
            String flightDesignator = readStringValidated("Flight designator (e.g. TP1234): ", val -> new FlightDesignator(val));
            String flightType = readStringValidated("Flight type (REGULAR/CHARTER): ", val -> FlightType.valueOf(val.toUpperCase()));
            String routeDesignator = readStringValidated("Route designator: ", val -> new RouteDesignator(val));
            String aircraftRegistrationStr = Console.readLine("Aircraft registration (e.g. CS-TPA) [Optional]: ");
            String globalDepartureAirport = readStringValidated("Global departure airport (IATA/ICAO): ", val -> new IataCode(val));
            String globalDepartureDate = readStringValidated("Global departure date (YYYY-MM-DD): ", val -> LocalDate.parse(val));
            String globalDepartureTime = readStringValidated("Global departure time (HH:MM): ", val -> LocalTime.parse(val));
            
            String globalArrivalAirport = readStringValidated("Global arrival airport (IATA/ICAO): ", val -> new IataCode(val));
            
            String globalArrivalDate;
            String globalArrivalTime;
            while (true) {
                globalArrivalDate = readStringValidated("Global arrival date (YYYY-MM-DD): ", val -> LocalDate.parse(val));
                globalArrivalTime = readStringValidated("Global arrival time (HH:MM): ", val -> LocalTime.parse(val));
                
                LocalDateTime dep = LocalDateTime.of(LocalDate.parse(globalDepartureDate), LocalTime.parse(globalDepartureTime));
                LocalDateTime arr = LocalDateTime.of(LocalDate.parse(globalArrivalDate), LocalTime.parse(globalArrivalTime));
                
                if (arr.isBefore(dep)) {
                    System.out.println("❌ Erro: A data/hora de chegada não pode ser anterior à data/hora de partida. Tente novamente.");
                } else {
                    break;
                }
            }

            theController.startFlightPlan(flightDesignator, flightType, routeDesignator,
                    globalDepartureAirport, globalDepartureDate, globalDepartureTime,
                    globalArrivalAirport, globalArrivalDate, globalArrivalTime, aircraftRegistrationStr);

            // Passo B
            int legNumber = 1;
            boolean addMoreLegs = true;
            int totalSegments = 0;

            while (addMoreLegs) {
                System.out.println("\n== Leg " + legNumber + " ==");
                String fromAirport = readStringValidated("From airport (IATA/ICAO): ", val -> new IataCode(val));
                String toAirport = readStringValidated("To airport (IATA/ICAO): ", val -> new IataCode(val));
                
                String departureTime;
                String arrivalTime;
                while (true) {
                    departureTime = readStringValidated("Departure time (HH:MM): ", val -> LocalTime.parse(val));
                    arrivalTime = readStringValidated("Arrival time (HH:MM): ", val -> LocalTime.parse(val));
                    
                    LocalDateTime legDep = LocalDateTime.of(LocalDate.parse(globalDepartureDate), LocalTime.parse(departureTime));
                    LocalDateTime legArr = LocalDateTime.of(LocalDate.parse(globalDepartureDate), LocalTime.parse(arrivalTime));
                    
                    if (!legArr.isAfter(legDep)) {
                        System.out.println("❌ Erro: A hora de chegada do leg deve ser posterior à hora de partida. Tente novamente.");
                    } else {
                        break;
                    }
                }
                
                double fuelAmount = readDoubleValidated("Fuel amount (kg): ", val -> new FuelLoad(val));

                theController.startLeg(legNumber, fromAirport, toAirport, departureTime, arrivalTime, fuelAmount);

                String addProfile = Console.readLine("\nAdd flight profile? (y/n): ");
                if (addProfile.trim().equalsIgnoreCase("y")) {
                    double climbSpeed = readDoubleValidated("Climb speed (knots): ", val -> new PhaseSpeed(val));
                    double climbAltitude = readDoubleValidated("Climb altitude (metres): ", val -> new PhaseAltitude(val));
                    double cruiseSpeed = readDoubleValidated("Cruise speed (knots): ", val -> new PhaseSpeed(val));
                    double descendSpeed = readDoubleValidated("Descend speed (knots): ", val -> new PhaseSpeed(val));
                    double descendAltitude = readDoubleValidated("Descend altitude (metres): ", val -> new PhaseAltitude(val));
                    theController.addFlightProfile(climbSpeed, climbAltitude, cruiseSpeed, descendSpeed, descendAltitude);
                }

                int segmentNumber = 1;
                boolean addMoreSegments = true;
                while (addMoreSegments) {
                    System.out.println("\n== Segment " + segmentNumber + " ==");
                    double startLat;
                    double startLon;
                    while (true) {
                        startLat = Console.readDouble("Start latitude: ");
                        startLon = Console.readDouble("Start longitude: ");
                        try {
                            new Coordinates(startLat, startLon);
                            break;
                        } catch (Exception e) {
                            System.out.println("❌ Erro: " + e.getMessage() + " Tente novamente.");
                        }
                    }
                    
                    double endLat;
                    double endLon;
                    while (true) {
                        endLat = Console.readDouble("End latitude: ");
                        endLon = Console.readDouble("End longitude: ");
                        try {
                            new Coordinates(endLat, endLon);
                            break;
                        } catch (Exception e) {
                            System.out.println("❌ Erro: " + e.getMessage() + " Tente novamente.");
                        }
                    }
                    
                    int altitudeFeet;
                    int widthFeet;
                    while (true) {
                        altitudeFeet = Console.readInteger("Altitude (feet): ");
                        widthFeet = Console.readInteger("Width (feet): ");
                        try {
                            new AltitudeSlot(altitudeFeet, widthFeet);
                            break;
                        } catch (Exception e) {
                            System.out.println("❌ Erro: " + e.getMessage() + " Tente novamente.");
                        }
                    }
                    
                    int windDirection;
                    double windSpeed;
                    while (true) {
                        windDirection = Console.readInteger("Wind direction (degrees): ");
                        windSpeed = Console.readDouble("Wind speed (knots): ");
                        try {
                            new WindCondition(windDirection, windSpeed);
                            break;
                        } catch (Exception e) {
                            System.out.println("❌ Erro: " + e.getMessage() + " Tente novamente.");
                        }
                    }

                    theController.addSegment(startLat, startLon, endLat, endLon, altitudeFeet, widthFeet, windDirection, windSpeed);
                    totalSegments++;
                    segmentNumber++;

                    String moreSegments = Console.readLine("Add another segment? (y/n): ");
                    if (!moreSegments.trim().equalsIgnoreCase("y")) {
                        addMoreSegments = false;
                    }
                }

                theController.endLeg();

                String moreLegs = Console.readLine("\nAdd another leg? (y/n): ");
                if (!moreLegs.trim().equalsIgnoreCase("y")) {
                    addMoreLegs = false;
                } else {
                    legNumber++;
                }
            }

            FlightPlan fp = theController.build();

            // Passo C
            System.out.println("\nFlight plan " + fp.flightDesignator().value() + " created successfully with " + fp.legs().size() + " leg(s) and " + totalSegments + " segment(s).");

        } catch (Exception e) {
            System.out.println("\n❌ ERRO NA CRIAÇÃO:");
            System.out.println(e.getMessage());
        }

        return false;
    }

    @Override
    public String headline() {
        return "Create Flight Plan";
    }

    private interface Validator<T> {
        void validate(T input) throws Exception;
    }

    private String readStringValidated(String prompt, Validator<String> validator) {
        while (true) {
            String val = Console.readLine(prompt);
            try {
                validator.validate(val);
                return val;
            } catch (Exception e) {
                System.out.println("❌ Erro: " + e.getMessage() + " Tente novamente.");
            }
        }
    }
    
    private double readDoubleValidated(String prompt, Validator<Double> validator) {
        while (true) {
            double val = Console.readDouble(prompt);
            try {
                validator.validate(val);
                return val;
            } catch (Exception e) {
                System.out.println("❌ Erro: " + e.getMessage() + " Tente novamente.");
            }
        }
    }
}
