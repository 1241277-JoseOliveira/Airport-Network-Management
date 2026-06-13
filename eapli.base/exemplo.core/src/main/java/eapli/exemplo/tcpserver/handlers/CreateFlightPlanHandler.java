package eapli.exemplo.tcpserver.handlers;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import eapli.exemplo.flightplanmanagement.application.CreateFlightPlanController;
import eapli.exemplo.tcpserver.protocol.TcpRequest;
import eapli.exemplo.tcpserver.protocol.TcpResponse;
import eapli.exemplo.tcpserver.session.SessionManager;

/**
 * Handles CREATE_FLIGHT_PLAN requests (US080).
 */
public class CreateFlightPlanHandler {

    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static final String REQUIRED_ROLE = "PILOT";
    private CreateFlightPlanController controller;

    public CreateFlightPlanHandler() {
        this.controller = null;
    }

    public CreateFlightPlanHandler(CreateFlightPlanController controller) {
        this.controller = controller;
    }

    private CreateFlightPlanController getController() {
        if (this.controller == null) {
            return new CreateFlightPlanController();
        }
        return this.controller;
    }

    public TcpResponse handle(final TcpRequest request) {
        final var maybeSession = SessionManager.getInstance().validate(request.token());
        if (maybeSession.isEmpty() || !REQUIRED_ROLE.equals(maybeSession.get().role())) {
            return TcpResponse.unauthorized();
        }

        final var data = request.data();
        if (data == null || !data.has("flightDesignator")) {
            return TcpResponse.error("Missing flight plan details.");
        }

        try {
            // Passo A
            String flightDesignator = data.get("flightDesignator").asText();
            String flightType = data.get("flightType").asText();
            String routeDesignator = data.get("routeDesignator").asText();
            String aircraftRegistration = data.has("aircraftRegistration") ? data.get("aircraftRegistration").asText() : "";
            String globalDepartureAirport = data.get("globalDepartureAirport").asText();
            String globalDepartureDate = data.get("globalDepartureDate").asText();
            String globalDepartureTime = data.get("globalDepartureTime").asText();
            String globalArrivalAirport = data.get("globalArrivalAirport").asText();
            String globalArrivalDate = data.get("globalArrivalDate").asText();
            String globalArrivalTime = data.get("globalArrivalTime").asText();

            getController().startFlightPlan(flightDesignator, flightType, routeDesignator,
                    globalDepartureAirport, globalDepartureDate, globalDepartureTime,
                    globalArrivalAirport, globalArrivalDate, globalArrivalTime, aircraftRegistration);

            // Passo B
            if (data.has("legs") && data.get("legs").isArray()) {
                for (JsonNode legNode : data.get("legs")) {
                    int legNumber = legNode.get("legNumber").asInt();
                    String fromAirport = legNode.get("fromAirport").asText();
                    String toAirport = legNode.get("toAirport").asText();
                    String departureTime = legNode.get("departureTime").asText();
                    String arrivalTime = legNode.get("arrivalTime").asText();
                    double fuelAmount = legNode.get("fuelAmount").asDouble();

                    getController().startLeg(legNumber, fromAirport, toAirport, departureTime, arrivalTime, fuelAmount);

                    if (legNode.has("profile")) {
                        JsonNode profileNode = legNode.get("profile");
                        getController().addFlightProfile(
                                profileNode.get("climbSpeed").asDouble(),
                                profileNode.get("climbAltitude").asDouble(),
                                profileNode.get("cruiseSpeed").asDouble(),
                                profileNode.get("descendSpeed").asDouble(),
                                profileNode.get("descendAltitude").asDouble()
                        );
                    }

                    if (legNode.has("segments") && legNode.get("segments").isArray()) {
                        for (JsonNode segNode : legNode.get("segments")) {
                            getController().addSegment(
                                    segNode.get("startLat").asDouble(),
                                    segNode.get("startLon").asDouble(),
                                    segNode.get("endLat").asDouble(),
                                    segNode.get("endLon").asDouble(),
                                    segNode.get("altitudeFeet").asInt(),
                                    segNode.get("widthFeet").asInt(),
                                    segNode.get("windDirection").asInt(),
                                    segNode.get("windSpeed").asDouble()
                            );
                        }
                    }

                    getController().endLeg();
                }
            }

            var fp = getController().build();

            System.out.println("[CreateFlightPlanHandler] Created flight plan: " + fp.flightDesignator().value());
            return TcpResponse.ok("Flight plan " + fp.flightDesignator().value() + " created successfully via remote client.", null);

        } catch (Exception e) {
            e.printStackTrace();
            return TcpResponse.error("Error creating flight plan: " + e.getMessage());
        }
    }
}
