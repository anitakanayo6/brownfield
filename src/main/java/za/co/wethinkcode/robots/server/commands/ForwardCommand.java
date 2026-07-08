package za.co.wethinkcode.robots.server.commands;

import za.co.wethinkcode.robots.protocol.Response;
import za.co.wethinkcode.robots.server.robot.Robot;
import za.co.wethinkcode.robots.world.World;

import java.util.Map;

public class ForwardCommand implements Command {
    private final String[] args;

    public ForwardCommand(String[] args) {
        this.args = args;
    }

    @Override
    public Response execute(Robot robot, World world) {
        if (args == null || args.length < 1)
            return Response.error("Could not parse arguments");

        int steps;

        try {
            steps = Integer.parseInt(args[0]);
        } catch (NumberFormatException e) {
            return Response.error("Invalid number of steps");
        }
        boolean full =
                world.tryMove(robot, robot.getDirection(), steps);

        return Response.ok(
                Map.of("message", full ? "Done" : "Obstructed"),
                robot.stateMap()
        );
    }
}