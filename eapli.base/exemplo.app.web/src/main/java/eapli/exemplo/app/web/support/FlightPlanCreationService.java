package eapli.exemplo.app.web.support;

import com.fasterxml.jackson.databind.JsonNode;
import eapli.exemplo.flightplanmanagement.application.CreateFlightPlanController;
import eapli.exemplo.flightplanmanagement.domain.FlightPlan;

public final class FlightPlanCreationService {

    private FlightPlanCreationService() {
    }

    public static FlightPlan createFromJson(final JsonNode data) {
        final CreateFlightPlanController controller = new CreateFlightPlanController();

        controller.startFlightPlan(
                data.get("flightDesignator").asText(),
                data.get("flightType").asText(),
                data.get("routeDesignator").asText(),
                data.get("globalDepartureAirport").asText(),
                data.get("globalDepartureDate").asText(),
                data.get("globalDepartureTime").asText(),
                data.get("globalArrivalAirport").asText(),
                data.get("globalArrivalDate").asText(),
                data.get("globalArrivalTime").asText(),
                data.has("aircraftRegistration") ? data.get("aircraftRegistration").asText() : "");

        if (data.has("legs") && data.get("legs").isArray()) {
            for (final JsonNode legNode : data.get("legs")) {
                controller.startLeg(
                        legNode.get("legNumber").asInt(),
                        legNode.get("fromAirport").asText(),
                        legNode.get("toAirport").asText(),
                        legNode.get("departureTime").asText(),
                        legNode.get("arrivalTime").asText(),
                        legNode.get("fuelAmount").asDouble());

                if (legNode.has("profile")) {
                    final JsonNode profileNode = legNode.get("profile");
                    controller.addFlightProfile(
                            profileNode.get("climbSpeed").asDouble(),
                            profileNode.get("climbAltitude").asDouble(),
                            profileNode.get("cruiseSpeed").asDouble(),
                            profileNode.get("descendSpeed").asDouble(),
                            profileNode.get("descendAltitude").asDouble());
                }

                if (legNode.has("segments") && legNode.get("segments").isArray()) {
                    for (final JsonNode segNode : legNode.get("segments")) {
                        controller.addSegment(
                                segNode.get("startLat").asDouble(),
                                segNode.get("startLon").asDouble(),
                                segNode.get("endLat").asDouble(),
                                segNode.get("endLon").asDouble(),
                                segNode.get("altitudeFeet").asInt(),
                                segNode.get("widthFeet").asInt(),
                                segNode.get("windDirection").asInt(),
                                segNode.get("windSpeed").asDouble());
                    }
                }
                controller.endLeg();
            }
        }
        return controller.build();
    }
}
