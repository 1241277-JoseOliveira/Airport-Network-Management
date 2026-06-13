package eapli.exemplo.tcpserver.handlers;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import eapli.exemplo.aircontrolarea.domain.AirControlArea;
import eapli.exemplo.tcpserver.protocol.TcpRequest;
import eapli.exemplo.tcpserver.protocol.TcpResponse;
import eapli.exemplo.tcpserver.session.SessionManager;
import eapli.exemplo.weathermanagement.application.ConsultWeatherDataController;

/**
 * Handles LIST_AIR_CONTROL_AREAS requests.
 */
public class ListAirControlAreasHandler {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    public TcpResponse handle(final TcpRequest request) {
        final var maybeSession = SessionManager.getInstance().validate(request.token());
        if (maybeSession.isEmpty()) {
            return TcpResponse.unauthorized();
        }

        try {
            ConsultWeatherDataController controller = new ConsultWeatherDataController();
            Iterable<AirControlArea> areas = controller.airControlAreas();

            ObjectNode responseData = MAPPER.createObjectNode();
            ArrayNode areasArray = responseData.putArray("areas");

            for (AirControlArea area : areas) {
                areasArray.add(area.areaCode().toString());
            }

            return TcpResponse.ok("Air Control Areas listed successfully.", responseData);
        } catch (Exception e) {
            return TcpResponse.error("Error listing air control areas: " + e.getMessage());
        }
    }
}
