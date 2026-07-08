package za.co.wethinkcode.robots.server.commands;

import za.co.wethinkcode.robots.protocol.Response;
import za.co.wethinkcode.robots.world.World;

import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Handles the "robots" admin command.
 *
 * Returns a list of all robot names currently registered in the world.
 * This is a server-side utility command used via the CLI, not by robot clients.
 */
public class RobotsCommand {

    /**
     * Executes the robots command and returns a list of active robot names.
     *
     * @param command the raw command string — must not be null
     * @param world   the current world instance to query
     * @return an OK response containing the list of robot names,
     *         or an ERROR response if the command is null
     */
    public Response execute(String command, World world) {

        if (command == null) {
            return new Response(
                    "ERROR",
                    Map.of("message", "invalid command in RobotsCommand"),
                    null
            );
        }

        // Collect all robot names from the world into a list
        List<String> names = Collections.list(world.getRobots());

        return new Response("OK", Map.of("robots", names), null);
    }
}