package za.co.wethinkcode.robots.server.commands;

import za.co.wethinkcode.robots.protocol.Response;
import za.co.wethinkcode.robots.server.robot.Robot;
import za.co.wethinkcode.robots.world.World;
import java.util.LinkedHashMap;
import java.util.Map;

public class FireCommand implements Command {

    @Override
    public Response execute(Robot robot, World world) {
        if (!robot.fireShot())
            return Response.ok(Map.of("message","No shots left"), robot.stateMap());

        Robot hit = world.fireFrom(robot, robot.getRange());
        if (hit == null) return Response.ok(Map.of("message","Miss"), robot.stateMap());

        boolean killed = hit.takeHit();
        int dist = Math.abs(hit.getX() - robot.getX())
                + Math.abs(hit.getY() - robot.getY());
        if (killed) world.removeRobot(hit.getName());

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("message",  "Hit");
        data.put("distance", dist);
        data.put("robot",    hit.getName());
        data.put("state",    hit.stateMap());

        return new Response("OK", data, robot.stateMap());

    }

}