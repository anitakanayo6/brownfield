package za.co.wethinkcode.robots.server;

import za.co.wethinkcode.robots.protocol.Request;
import za.co.wethinkcode.robots.protocol.Response;
import za.co.wethinkcode.robots.server.commands.*;
import za.co.wethinkcode.robots.server.robot.Robot;
import za.co.wethinkcode.robots.world.World;

/**
 * Routes incoming client requests to the correct command handler.
 *
 * Responsibilities:
 * - Extracts robot name, command, and arguments from the request
 * - Handles the special "launch" command before robot lookup
 * - Maps all other commands to their {@link Command} implementation
 * - Returns appropriate error responses for unknown or invalid commands
 */
public class CommandRouter {

    /**
     * Routes a parsed request to the correct command and executes it.
     *
     * The launch command is handled separately because the robot does not
     * exist in the world yet at that point. All other commands require the
     * robot to already be present in the world.
     *
     * @param request the incoming client request
     * @param world   the shared world instance
     * @return the response to send back to the client
     */
    public Response routeRequest(Request request, World world) {
        try {
            String name    = request.getRobotName();
            String command = request.getCommand() != null ? request.getCommand().trim().toLowerCase() : null;
            String[] args  = request.getArguments();

            // Launch is handled first — robot doesn't exist in the world yet
            if ("launch".equals(command))
                return new LaunchCommand(name, args).execute(null, world);

            // Check if command is supported before looking up the robot
            if(!isSupportedCommand(command))
                return Response.error("Unsupported command");

            // All other commands require the robot to already be in the world
            Robot robot = world.getRobot(name);
            if (robot == null)
                return Response.error("Robot '" + name + "' is not in the world. Launch first.");

            // Map command string to its corresponding Command implementation
            Command cmd = switch (command) {
                case "state"        -> new StateCommand();
                case "look"         -> new LookCommand();
                case "forward"      -> new ForwardCommand(args);
                case "back"         -> new BackCommand(args);
                case "turn"         -> new TurnCommand(args);
                case "fire"         -> new FireCommand();
                case "reload"       -> new ReloadCommand();
                case "repair"       -> new RepairCommand();
                case "exit", "quit" -> new QuitCommand(name);
                default -> (r, w) -> Response.error("Unsupported command");
            };

            return cmd.execute(robot, world);

        } catch (NumberFormatException nfe) {
            // Thrown when command arguments cannot be parsed as numbers
            return Response.error("Could not parse arguments");
        } catch (Exception e) {
            return Response.error("Server error: " + e.getMessage());
        }
    }

    // helper method to check if a command id supported

    private boolean isSupportedCommand(String command) {
        return switch (command) {
            case "state", "look", "forward", "back",
                 "turn", "fire", "reload", "repair",
                 "exit", "quit" -> true;
            default -> false;
        };
    }
}