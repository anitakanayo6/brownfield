package za.co.wethinkcode.robots.server;

import za.co.wethinkcode.robots.world.World;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Scanner;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Simple command-line interface for interacting with the server while it is running.
 * Handles basic administrative commands such as viewing robots and shutting down the server.
 */
public class ServerCli {

    /**
     * Runs the CLI loop until the server is stopped.
     */
    public static void run(
            AtomicBoolean running,
            World world,
            Server server,
            Scanner scanner
    ) {
        while (running.get()) {

            System.out.print("\nrobot-world ? ");

            String input = scanner.nextLine().trim().toLowerCase();

            switch (input) {

                case "help" -> printHelp();

                case "robots" -> {
                    ArrayList<String> robots = Collections.list(world.getRobots());
                    if (robots.isEmpty()) {
                        System.out.println("(no robots)");
                    } else {
                        robots.forEach(System.out::println);
                    }
                }

                case "dump" -> System.out.println(world.dumpString());

                case "quit" -> {
                    server.stop();
                    return;
                }

                default -> System.out.println("unknown command (type 'help')");
            }
        }
    }

    /**
     * Displays available CLI commands.
     */
    private static void printHelp() {
        System.out.println("""
commands:
  help    → show commands
  robots  → list connected robots
  dump    → show world state
  quit    → stop server
        """);
    }
}