package eapli.exemplo.tcppilot.ui;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import eapli.exemplo.tcppilot.session.TcpClientSession;
import eapli.exemplo.tcpserver.protocol.TcpRequest;
import eapli.exemplo.tcpserver.protocol.TcpResponse;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

public class CreateFlightPlanRemoteUI {

    private static final ObjectMapper MAPPER = new ObjectMapper();
    private final TcpClientSession session;
    private final Scanner scanner;

    public CreateFlightPlanRemoteUI(final TcpClientSession session) {
        this.session = session;
        this.scanner = new Scanner(System.in);
    }

    public void show() {
        System.out.println("== Create Flight Plan ==");

        try {
            ObjectNode root = MAPPER.createObjectNode();

            // Passo A
            String flightDesignator = readString("Flight designator (e.g. TP1234): ", false);
            String flightType = readString("Flight type (REGULAR/CHARTER): ", false);
            String routeDesignator = readString("Route designator: ", false);
            String aircraftRegistrationStr = readString("Aircraft registration (e.g. CS-TPA) [Optional]: ", true);
            String globalDepartureAirport = readString("Global departure airport (IATA/ICAO): ", false);
            String globalDepartureDate = readDate("Global departure date (YYYY-MM-DD): ");
            String globalDepartureTime = readTime("Global departure time (HH:MM): ");
            String globalArrivalAirport = readString("Global arrival airport (IATA/ICAO): ", false);
            
            String globalArrivalDate;
            String globalArrivalTime;
            while (true) {
                globalArrivalDate = readDate("Global arrival date (YYYY-MM-DD): ");
                globalArrivalTime = readTime("Global arrival time (HH:MM): ");
                
                LocalDateTime dep = LocalDateTime.of(LocalDate.parse(globalDepartureDate), LocalTime.parse(globalDepartureTime));
                LocalDateTime arr = LocalDateTime.of(LocalDate.parse(globalArrivalDate), LocalTime.parse(globalArrivalTime));
                
                if (arr.isBefore(dep)) {
                    System.out.println("❌ Erro: A data/hora de chegada não pode ser anterior à data/hora de partida. Tente novamente.");
                } else {
                    break;
                }
            }

            root.put("flightDesignator", flightDesignator);
            root.put("flightType", flightType);
            root.put("routeDesignator", routeDesignator);
            if (!aircraftRegistrationStr.isEmpty()) {
                root.put("aircraftRegistration", aircraftRegistrationStr);
            }
            root.put("globalDepartureAirport", globalDepartureAirport);
            root.put("globalDepartureDate", globalDepartureDate);
            root.put("globalDepartureTime", globalDepartureTime);
            root.put("globalArrivalAirport", globalArrivalAirport);
            root.put("globalArrivalDate", globalArrivalDate);
            root.put("globalArrivalTime", globalArrivalTime);

            // Passo B
            ArrayNode legsArray = MAPPER.createArrayNode();
            int legNumber = 1;
            boolean addMoreLegs = true;

            while (addMoreLegs) {
                System.out.println("\n== Leg " + legNumber + " ==");
                ObjectNode legNode = MAPPER.createObjectNode();
                legNode.put("legNumber", legNumber);
                legNode.put("fromAirport", readString("From airport (IATA/ICAO): ", false));
                legNode.put("toAirport", readString("To airport (IATA/ICAO): ", false));
                
                String departureTime;
                String arrivalTime;
                while (true) {
                    departureTime = readTime("Departure time (HH:MM): ");
                    arrivalTime = readTime("Arrival time (HH:MM): ");
                    
                    LocalDateTime legDep = LocalDateTime.of(LocalDate.parse(globalDepartureDate), LocalTime.parse(departureTime));
                    LocalDateTime legArr = LocalDateTime.of(LocalDate.parse(globalDepartureDate), LocalTime.parse(arrivalTime));
                    
                    if (!legArr.isAfter(legDep)) {
                        System.out.println("❌ Erro: A hora de chegada do leg deve ser posterior à hora de partida. Tente novamente.");
                    } else {
                        break;
                    }
                }
                
                legNode.put("departureTime", departureTime);
                legNode.put("arrivalTime", arrivalTime);
                legNode.put("fuelAmount", readDouble("Fuel amount (kg): "));

                String addProfile = readString("\nAdd flight profile? (y/n): ", true);
                if (addProfile.trim().equalsIgnoreCase("y")) {
                    ObjectNode profileNode = MAPPER.createObjectNode();
                    profileNode.put("climbSpeed", readDouble("Climb speed (knots): "));
                    profileNode.put("climbAltitude", readDouble("Climb altitude (metres): "));
                    profileNode.put("cruiseSpeed", readDouble("Cruise speed (knots): "));
                    profileNode.put("descendSpeed", readDouble("Descend speed (knots): "));
                    profileNode.put("descendAltitude", readDouble("Descend altitude (metres): "));
                    legNode.set("profile", profileNode);
                }

                ArrayNode segmentsArray = MAPPER.createArrayNode();
                int segmentNumber = 1;
                boolean addMoreSegments = true;
                while (addMoreSegments) {
                    System.out.println("\n== Segment " + segmentNumber + " ==");
                    ObjectNode segmentNode = MAPPER.createObjectNode();
                    segmentNode.put("startLat", readDouble("Start latitude: "));
                    segmentNode.put("startLon", readDouble("Start longitude: "));
                    segmentNode.put("endLat", readDouble("End latitude: "));
                    segmentNode.put("endLon", readDouble("End longitude: "));
                    segmentNode.put("altitudeFeet", readInteger("Altitude (feet): "));
                    segmentNode.put("widthFeet", readInteger("Width (feet): "));
                    segmentNode.put("windDirection", readInteger("Wind direction (degrees): "));
                    segmentNode.put("windSpeed", readDouble("Wind speed (knots): "));

                    segmentsArray.add(segmentNode);
                    segmentNumber++;

                    String moreSegments = readString("Add another segment? (y/n): ", true);
                    if (!moreSegments.trim().equalsIgnoreCase("y")) {
                        addMoreSegments = false;
                    }
                }
                legNode.set("segments", segmentsArray);
                legsArray.add(legNode);

                String moreLegs = readString("\nAdd another leg? (y/n): ", true);
                if (!moreLegs.trim().equalsIgnoreCase("y")) {
                    addMoreLegs = false;
                } else {
                    legNumber++;
                }
            }
            root.set("legs", legsArray);

            // Enviar pedido
            sendAndPrintResponse("CREATE_FLIGHT_PLAN", root);

        } catch (Exception e) {
            System.out.println("\n❌ ERRO NA CRIAÇÃO:");
            System.out.println(e.getMessage());
        }
    }

    private void sendAndPrintResponse(final String action, final ObjectNode data) {
        try {
            final String token = session.token();
            final String dataJson = MAPPER.writeValueAsString(data);
            final String json = String.format("{\"action\":\"%s\",\"token\":\"%s\",\"data\":%s}",
                    action, token, dataJson);
                    
            final TcpRequest request = TcpRequest.fromJson(json);
            final TcpResponse resp = session.connection().send(request);

            if ("OK".equals(resp.status())) {
                System.out.println("\n[OK] " + resp.message());
            } else if ("UNAUTHORIZED".equals(resp.status())) {
                System.out.println("\n[ACCESS DENIED] " + resp.message());
            } else {
                System.out.println("\n[ERROR] " + resp.message());
            }
        } catch (final IOException e) {
            System.out.println("\n[ERROR] Could not communicate with the server: " + e.getMessage());
        }
    }

    private String readString(String prompt, boolean allowEmpty) {
        while (true) {
            System.out.print(prompt);
            String val = scanner.nextLine().trim();
            if (val.isEmpty() && !allowEmpty) {
                System.out.println("❌ Erro: não pode ser vazio. Tente novamente.");
            } else {
                return val;
            }
        }
    }

    private String readDate(String prompt) {
        while (true) {
            System.out.print(prompt);
            String val = scanner.nextLine().trim();
            try {
                LocalDate.parse(val);
                return val;
            } catch (DateTimeParseException e) {
                System.out.println("❌ Erro: formato de data inválido (YYYY-MM-DD). Tente novamente.");
            }
        }
    }

    private String readTime(String prompt) {
        while (true) {
            System.out.print(prompt);
            String val = scanner.nextLine().trim();
            try {
                LocalTime.parse(val);
                return val;
            } catch (DateTimeParseException e) {
                System.out.println("❌ Erro: formato de hora inválido (HH:MM). Tente novamente.");
            }
        }
    }

    private double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            String val = scanner.nextLine().trim();
            try {
                return Double.parseDouble(val);
            } catch (NumberFormatException e) {
                System.out.println("❌ Erro: número inválido. Tente novamente.");
            }
        }
    }

    private int readInteger(String prompt) {
        while (true) {
            System.out.print(prompt);
            String val = scanner.nextLine().trim();
            try {
                return Integer.parseInt(val);
            } catch (NumberFormatException e) {
                System.out.println("❌ Erro: número inteiro inválido. Tente novamente.");
            }
        }
    }
}
