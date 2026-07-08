package za.co.wethinkcode.robots.server.commands;

import za.co.wethinkcode.robots.protocol.Response;
import za.co.wethinkcode.robots.server.robot.Robot;
import za.co.wethinkcode.robots.world.World;

import java.util.Map;

public class BackCommand implements Command {
    private final String[] args;

    public BackCommand(String[] args) { this.args = args; }

    @Override
    public Response execute(Robot robot, World world) {
        if (args == null || args.length < 1)
            return Response.error("Could not parse arguments");

        int steps = Integer.parseInt(args[0]);
        boolean full = world.tryMove(robot, robot.getDirection().opposite(), steps);

        if (robot.isDead()) return Response.ok(Map.of("message","Fell"), robot.stateMap());
        return Response.ok(Map.of("message", full ? "Done" : "Obstructed"), robot.stateMap());
    }
}