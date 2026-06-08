package eapli.exemplo.tcpserver.protocol;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * Represents an incoming TCP request.
 */
public class TcpRequest {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private final String action;
    private final String token;
    private final JsonNode data;
    private final String clientIp;
    private final int clientPort;

    @JsonCreator
    public TcpRequest(
            @JsonProperty("action") final String action,
            @JsonProperty("token") final String token,
            @JsonProperty("data") final JsonNode data) {
        this.action = action;
        this.token = token;
        this.data = data;
        this.clientIp = "UNKNOWN";
        this.clientPort = -1;
    }

    private TcpRequest(final String action, final String token, final JsonNode data, final String clientIp, final int clientPort) {
        this.action = action;
        this.token = token;
        this.data = data;
        this.clientIp = clientIp;
        this.clientPort = clientPort;
    }

    public String action() {
        return action;
    }

    public String token() {
        return token;
    }

    public JsonNode data() {
        return data;
    }

    public String clientIp() {
        return clientIp;
    }

    public int clientPort() {
        return clientPort;
    }

    /**
     * Creates a copy of this request, attaching the client connection details.
     *
     * @param ip   The client IP
     * @param port The client port
     * @return A new TcpRequest instance with the IP and port.
     */
    public TcpRequest withClientInfo(final String ip, final int port) {
        return new TcpRequest(this.action, this.token, this.data, ip, port);
    }

    /**
     * Parses a raw JSON string into a TcpRequest.
     * 
     * @param json The raw JSON string
     * @return The parsed TcpRequest
     * @throws IllegalArgumentException if the JSON is malformed
     */
    public static TcpRequest fromJson(final String json) {
        try {
            return MAPPER.readValue(json, TcpRequest.class);
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("Malformed JSON request: " + e.getMessage(), e);
        }
    }
}
