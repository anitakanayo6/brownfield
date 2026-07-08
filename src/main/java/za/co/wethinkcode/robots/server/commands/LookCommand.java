package za.co.wethinkcode.robots.server.commands;

import za.co.wethinkcode.robots.protocol.Response;
import za.co.wethinkcode.robots.server.robot.Robot;
import za.co.wethinkcode.robots.world.World;
import java.util.List;
import java.util.Map;

public class LookCommand implements Command {

    @Override
    public Response execute(Robot robot, World world) {
        List<Map<String, Object>> objects = world.look(robot);
        return Response.ok(Map.of("objects", objects), robot.stateMap());
    }
}