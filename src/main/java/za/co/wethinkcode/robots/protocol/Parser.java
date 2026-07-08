package za.co.wethinkcode.robots.protocol;

import org.json.JSONObject;


public class Parser {

    /**
     * Parse a JSON string from the client into a Request.
     * Expected format:
     * {
     * "robot": "HAL",
     * "command": "forward",
     * "arguments": ["10"]
     * }
     */
    public static Request fromJson(String json) {
        JSONObject obj = new JSONObject(json);
        String robot = obj.optString("robot");
        String command = obj.optString("command");

        if (robot.isBlank()) {
            throw new IllegalArgumentException("Robot name missing");
        }

        if (command.isBlank()) {
            throw new IllegalArgumentException("Command missing");
        }
        String[] args = new String[0];
        if (obj.has("arguments")) {
            var arr = obj.getJSONArray("arguments");
            args = new String[arr.length()];
            for (int i = 0; i < arr.length(); i++) {
                args[i] = arr.getString(i);
            }
        }
        return new Request(robot, command, args);
    }
}
