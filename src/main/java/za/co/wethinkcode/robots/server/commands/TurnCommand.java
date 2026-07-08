package za.co.wethinkcode.robots.server.commands;

import za.co.wethinkcode.robots.protocol.Response;
import za.co.wethinkcode.robots.server.robot.Robot;
import za.co.wethinkcode.robots.world.World;
import java.util.Map;

public class TurnCommand implements Command {
    private final String[] args;

    public TurnCommand(String[] args) { this.args = args; }

    @Override
    public Response execute(Robot robot, World world) {
        if (args == null || args.length < 1)
            return Response.error("Could not parse arguments");

        switch (args[0].toLowerCase()) {
            case "left"  -> robot.turnLeft();
            case "right" -> robot.turnRight();
            default -> { return Response.error("Could not parse arguments"); }
        }
        return Response.ok(Map.of("message","Done"), robot.stateMap());
    }
}
