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

    @JsonCreator
    public TcpRequest(
            @JsonProperty("action") final String action,
            @JsonProperty("token") final String token,
            @JsonProperty("data") final JsonNode data) {
        this.action = action;
        this.token = token;
        this.data = data;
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
