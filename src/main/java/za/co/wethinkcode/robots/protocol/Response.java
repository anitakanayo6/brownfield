package za.co.wethinkcode.robots.protocol;

import java.util.LinkedHashMap;
import java.util.Map;

public class Response {
    private final String result;
    private final Map<String, Object> data;
    private final Map<String, Object> state; // null when result==ERROR

    public Response(String result, Map<String,Object> data, Map<String, Object> state) {
        this.result = result;
        this.data = data;
        this.state = state;
    }

    public String toJson() { return Serializer.toJsonRespString(this); }

    public String getResult() { return result; }
    public Map<String, Object> getData() { return data; }
    public Map<String, Object> getState() { return state; }

    // Static helpers
    public static Response ok(Map<String, Object> data, Map<String, Object> state) {
        return new Response("OK", new LinkedHashMap<>(data), state);
    }

    public static Response error(String message) {
        return new Response("ERROR", Map.of("message", message), null);
    }
}
