package za.co.wethinkcode.robots.server.commands;

import za.co.wethinkcode.robots.protocol.Response;
import za.co.wethinkcode.robots.world.World;

/**
 * Handles the "dump" admin command.
 *
 * Returns the current state of the world for inspection.
 * This is a server-side utility command — it is not triggered by a robot client
 * but by the server admin via the CLI.
 */
public class DumpCommand {

    /**
     * Executes the dump command against the given world.
     *
     * @param command the raw command string (unused, reserved for future use)
     * @param world   the current world instance to inspect
     * @return an OK response — the world state is printed separately via the CLI
     */
    public Response execute(String command, World world) {
        return new Response("OK", null, null);
    }
}