package eapli.exemplo.tcpserver.protocol;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * Represents an outgoing TCP response.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class TcpResponse {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    @JsonProperty("status")
    private final String status;

    @JsonProperty("message")
    private final String message;

    @JsonProperty("data")
    private final JsonNode data;

    private TcpResponse(final String status, final String message, final JsonNode data) {
        this.status = status;
        this.message = message;
        this.data = data;
    }

    public String status() {
        return status;
    }

    public String message() {
        return message;
    }

    public JsonNode data() {
        return data;
    }

    public static TcpResponse ok(final String message) {
        return new TcpResponse("OK", message, null);
    }

    public static TcpResponse ok(final String message, final JsonNode data) {
        return new TcpResponse("OK", message, data);
    }

    public static TcpResponse error(final String message) {
        return new TcpResponse("ERROR", message, null);
    }

    public static TcpResponse unauthorized() {
        return new TcpResponse("UNAUTHORIZED", "Authentication required or invalid token", null);
    }

    /**
     * Serializes this response to a JSON string.
     * 
     * @return The JSON string representation
     */
    public String toJson() {
        try {
            return MAPPER.writeValueAsString(this);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Failed to serialize TcpResponse to JSON", e);
        }
    }
}
