package za.co.wethinkcode.robots.server;

import za.co.wethinkcode.robots.world.World;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.Collections;

/**
 * Reads and handles admin commands from stdin on a background thread.
 *
 * Supported commands:
 * - robots  — lists all robots currently in the world
 * - dump    — prints the full world state as a string
 * - quit    — shuts down the server process
 */
public class ServerConsole implements Runnable {

    private final World world;

    /**
     * Creates a new ServerConsole bound to the given world.
     *
     * @param world the shared world instance to inspect
     */
    public ServerConsole(World world) {
        this.world = world;
    }

    /**
     * Starts the console input loop.
     *
     * Reads lines from stdin and dispatches to the appropriate handler.
     * Runs until the process is terminated or stdin is closed.
     */
    @Override
    public void run() {
        try (BufferedReader in = new BufferedReader(new InputStreamReader(System.in))) {
            String line;
            System.out.println("Console ready. Commands: robots, dump, quit");

            while ((line = in.readLine()) != null) {
                switch (line.trim().toLowerCase()) {

                    case "quit" -> {
                        // Immediately terminates the JVM process
                        System.out.println("Shutting down world...");
                        System.exit(0);
                    }

                    case "robots" -> {
                        // Lists all robots currently registered in the world
                        if (Collections.list(world.getRobots()).isEmpty()) {
                            System.out.println("(no robots)");
                        }
                        for (String r : Collections.list(world.getRobots())) {
                            System.out.println(r);
                        }
                    }

                    case "dump" -> {
                        // Prints the full serialised world state
                        System.out.println(world.dumpString());
                    }

                    case "" -> {
                        // Ignore empty input lines
                    }

                    default -> System.out.println("Unknown: " + line);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}