package eapli.exemplo.tcpserver.handlers;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import eapli.exemplo.flightplanmanagement.application.InsertFlightWeatherDataController;
import eapli.exemplo.flightplanmanagement.application.ValidateFlightPlanController;
import eapli.exemplo.flightplanmanagement.domain.FlightPlan;
import eapli.exemplo.tcpserver.protocol.TcpRequest;
import eapli.exemplo.tcpserver.protocol.TcpResponse;
import eapli.exemplo.tcpserver.session.SessionManager;

import java.util.ArrayList;
import java.util.List;

/**
 * Handles LIST_FLIGHT_PLANS requests (US082 and US085).
 */
public class ListFlightPlansHandler {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    public TcpResponse handle(final TcpRequest request) {
        final var maybeSession = SessionManager.getInstance().validate(request.token());
        if (maybeSession.isEmpty()) {
            return TcpResponse.unauthorized();
        }

        final var data = request.data();
        String filter = "ALL_ELIGIBLE";
        if (data != null && data.has("filter")) {
            filter = data.get("filter").asText();
        }

        try {
            List<FlightPlan> plans = new ArrayList<>();
            
            if ("DRAFT".equalsIgnoreCase(filter)) {
                ValidateFlightPlanController vCtrl = new ValidateFlightPlanController();
                for (FlightPlan fp : vCtrl.listDraftFlightPlans()) {
                    plans.add(fp);
                }
            } else {
                // Default to ALL_ELIGIBLE for weather insertion
                InsertFlightWeatherDataController iCtrl = new InsertFlightWeatherDataController();
                plans.addAll(iCtrl.listFlightPlans());
            }

            ObjectNode responseData = MAPPER.createObjectNode();
            ArrayNode plansArray = responseData.putArray("plans");

            for (FlightPlan fp : plans) {
                ObjectNode pNode = MAPPER.createObjectNode();
                pNode.put("designator", fp.flightDesignator().value());
                
                String from = fp.legs().isEmpty() ? "?" : fp.legs().get(0).departure().airport().toString();
                String to = fp.legs().isEmpty() ? "?" : fp.legs().get(fp.legs().size() - 1).arrival().airport().toString();
                String date = fp.legs().isEmpty() ? "?" : fp.legs().get(0).departure().dateTime().toLocalDate().toString();
                
                pNode.put("from", from);
                pNode.put("to", to);
                pNode.put("date", date);
                pNode.put("status", fp.status().toString());
                
                plansArray.add(pNode);
            }

            return TcpResponse.ok("Flight Plans listed successfully.", responseData);
        } catch (Exception e) {
            return TcpResponse.error("Error listing flight plans: " + e.getMessage());
        }
    }
}
