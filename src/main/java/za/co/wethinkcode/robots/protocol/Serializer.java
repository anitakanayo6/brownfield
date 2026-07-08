package za.co.wethinkcode.robots.protocol;

import org.json.JSONObject;

public class Serializer {
    public static String toJsonRespString(Response response) {
        JSONObject obj = new JSONObject();
        obj.put("result", response.getResult());
        obj.put("data", response.getData() == null ? new JSONObject() : new JSONObject(response.getData()));
        if (response.getState() != null) {
            obj.put("state", new JSONObject(response.getState()));
        }
        return obj.toString();
    }

    public static String toJsonReqString(Request request) {
        JSONObject obj = new JSONObject();
        obj.put("robot", request.getRobotName());
        obj.put("command", request.getCommand());
        obj.put("arguments", request.getArguments());
        return obj.toString();
    }
}

