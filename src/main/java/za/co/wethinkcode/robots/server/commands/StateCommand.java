package za.co.wethinkcode.robots.server.commands;

import za.co.wethinkcode.robots.protocol.Response;
import za.co.wethinkcode.robots.server.robot.Robot;
import za.co.wethinkcode.robots.world.World;
import java.util.Map;

public class StateCommand implements Command {

    @Override
    public Response execute(Robot robot, World world) {
        return Response.ok(Map.of("message","OK"), robot.stateMap());
    }
}