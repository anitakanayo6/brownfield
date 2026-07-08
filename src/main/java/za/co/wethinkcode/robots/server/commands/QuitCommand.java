package za.co.wethinkcode.robots.server.commands;

import za.co.wethinkcode.robots.protocol.Response;
import za.co.wethinkcode.robots.server.robot.Robot;
import za.co.wethinkcode.robots.world.World;
import java.util.Map;

/**
 * Handles the "quit" or "exit" command from a robot client.
 *
 * Removes the robot from the world and sends a farewell response.
 * After this, the client connection is closed by {@link ClientHandler}.
 */
public class QuitCommand implements Command {

    // The name of the robot to remove from the world
    private final String name;

    /**
     * Creates a QuitCommand for the robot with the given name.
     *
     * @param name the robot's name
     */
    public QuitCommand(String name) {
        this.name = name;
    }

    /**
     * Removes the robot from the world and returns a goodbye response.
     *
     * @param robot the robot executing the command
     * @param world the shared world instance
     * @return an OK response with a farewell message and final robot state
     */
    @Override
    public Response execute(Robot robot, World world) {
        world.removeRobot(name);
        return Response.ok(Map.of("message", "Bye"), robot.stateMap());
    }
}