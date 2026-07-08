package za.co.wethinkcode.robots.client;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Arrays;
import java.util.List;

import za.co.wethinkcode.robots.protocol.Request;

public class Client {

    // ==========================================
    // ANSI ESCAPE CODES FOR UI COLORIZATION
    // ==========================================
    private static final String RESET = "\u001B[0m";
    private static final String RED = "\u001B[31m";
    private static final String GREEN = "\u001B[32m";
    private static final String YELLOW = "\u001B[33m";
    private static final String BLUE = "\u001B[34m";
    private static final String PURPLE = "\u001B[35m";
    private static final String CYAN = "\u001B[36m";
    private static final String WHITE = "\u001B[37m";
    private static final String BOLD = "\u001B[1m";

    // ==========================================
    // PRE-DEFINED ROBOT TEMPLATES
    // ==========================================
    private static class RobotTemplate {
        String templateName;
        String make;
        String shields;
        String shots;

        RobotTemplate(String templateName, String make, String shields, String shots) {
            this.templateName = templateName;
            this.make = make;
            this.shields = shields;
            this.shots = shots;
        }
    }

    // A static array containing the pre-configured characters/robots
    public static final List<RobotTemplate> PRESETS = Arrays.asList(
        new RobotTemplate("Vanguard (Tank)", "Hal", "8", "2"),
        new RobotTemplate("Specter (Scout)", "Venom", "4", "4"),
        new RobotTemplate("Striker (Sniper)", "Sirius", "2", "8")
    );

    public static void main(String[] args) {

        String host = "localhost";
        int port = 5000;

        // Allow overriding host/port from args
        for (String a : args) {
            if (a.startsWith("--host=")) {
                host = a.substring("--host=".length());
            } else if (a.startsWith("--port=")) {
                port = Integer.parseInt(a.substring("--port=".length()));
            }
        }

        try (

                Socket socket = new Socket(host, port);
                BufferedReader userInput = new BufferedReader(new InputStreamReader(System.in));
                BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                PrintWriter out = new PrintWriter(socket.getOutputStream(), true)

        )

        {String welcome = in.readLine();

            if (welcome != null) {
                displayResponse(welcome);
            }

            System.out.println(GREEN + BOLD + "Connected to server at " + host + ":" + port + RESET);
            printInstructions();

            String robotName = null;
            String line;

            List<String> validCommands = Arrays.asList(
                    "launch", "forward", "back", "turn",
                    "look", "state", "fire", "reload", "repair",
                    "quit", "exit", "help"
            );

            while (true) {
                System.out.print(CYAN + BOLD + "robot-world> " + RESET);
                line = userInput.readLine();

                if (line == null) break;

                line = line.trim();
                if (line.isEmpty()) continue;

                String[] parts = parseInput(line);
                String command = parts[0].toLowerCase();

                if (command.equals("left")) {
                    command = "turn";
                    parts = new String[]{"turn", "left"};
                }
                if (command.equals("right")) {
                    command = "turn";
                    parts = new String[]{"turn", "right"};
                }
                if (command.equals("backward")) {
                    command = "back";
                }

                if (command.equals("quit") || command.equals("exit")) {
                    System.out.println(YELLOW + "\n[!] Powering down... Goodbye!" + RESET);
                    break;
                }

                if (command.equals("help")) {
                    printInstructions();
                    continue;
                }

                if (!validCommands.contains(command)) {
                    System.out.println(RED + "Unknown command." + RESET);
                    System.out.println(WHITE + "Try: forward, back, turn, look, state, fire, reload, repair." + RESET);
                    continue;
                }

                String[] cmdArgs = new String[0];
                String name = robotName;

                // ==========================================
                // INTERACTIVE CHOOSE PLAYER SELECTION
                // ==========================================
                if (command.equals("launch")) {

                    // If the user typed arguments manually (e.g., launch DoomBot Hal 5 5), use them directly
                    if (parts.length >= 3) {
                        name = parts[1];
                        String make = parts[2];
                        String shields = parts.length > 3 ? parts[3] : "5";
                        String shots = parts.length > 4 ? parts[4] : "5";
                        cmdArgs = new String[]{make, shields, shots};
                    } else {
                        // Otherwise, offer the interactive selection menu
                        System.out.println("\n" + BLUE + "┌──────────────────────────────────────────┐");
                        System.out.println("│        CHOOSE YOUR ROBOT CHASSIS         │");
                        System.out.println("└──────────────────────────────────────────┘" + RESET);

                        // Print out preset selections dynamically
                        for (int i = 0; i < PRESETS.size(); i++) {
                            RobotTemplate t = PRESETS.get(i);
                            System.out.printf(WHITE + " [%d] " + YELLOW + "%-18s " + WHITE + "| Make: %-6s | Shields: %s | Shots: %s\n" + RESET,
                                    (i + 1), t.templateName, t.make, t.shields, t.shots);
                        }
                        System.out.println(WHITE + " [4] Custom Configuration (Manual Input)" + RESET);

                        System.out.print(CYAN + "\nSelect Chassis Index (1-4): " + RESET);
                        String choice = userInput.readLine().trim();

                        if (choice.equals("4")) {
                            // Fallback to manual prompt
                            System.out.println(YELLOW + "[!] Usage syntax: launch <name> <make> [shields] [shots]" + RESET);
                            continue;
                        }

                        int index;
                        try {
                            index = Integer.parseInt(choice) - 1;
                        } catch (Exception e) {
                            index = -1;
                        }

                        if (index < 0 || index >= PRESETS.size()) {
                            System.out.println(RED + "Invalid selection. Aborting deployment." + RESET);
                            continue;
                        }

                        // Ask for their custom nickname for the selected chassis class
                        System.out.print(CYAN + "Enter Robot Call-Sign / Name: " + RESET);
                        String chosenName = userInput.readLine().trim();
                        if (chosenName.isEmpty()) {
                            System.out.println(RED + "Call-sign cannot be blank." + RESET);
                            continue;
                        }

                        // Assign values automatically from selected preset
                        RobotTemplate selected = PRESETS.get(index);
                        name = chosenName;
                        cmdArgs = new String[]{selected.make, selected.shields, selected.shots};
                    }

                } else {
                    if (name == null) {
                        System.out.println(RED + "[!] Target offline. You must 'launch' your robot first." + RESET);
                        continue;
                    }

                    if ((command.equals("forward") || command.equals("back")) && parts.length < 2) {
                        System.out.println(YELLOW + "[!] Usage: " + command + " <steps>" + RESET);
                        continue;
                    }

                    if (command.equals("turn")) {
                        if (parts.length < 2 ||
                                !(parts[1].equalsIgnoreCase("left") || parts[1].equalsIgnoreCase("right"))) {
                            System.out.println(YELLOW + "[!] Usage: turn <left|right>" + RESET);
                            continue;
                        }
                    }

                    cmdArgs = (parts.length > 1)
                            ? Arrays.copyOfRange(parts, 1, parts.length)
                            : new String[0];
                }

                Request req = new Request(name, command, cmdArgs);

                System.out.println("\n" + PURPLE + "┌──────────────────────────────────────────┐");
                System.out.println("│ " + BOLD + "Executing System Instruction: " + command.toUpperCase() + RESET + PURPLE + " ".repeat(13 - command.length()) + "│");
                System.out.println("└──────────────────────────────────────────┘" + RESET);

                out.println(req.toJson());

                String response = in.readLine();
                if (response != null) {

                    if (command.equals("launch") && response.contains("\"result\":\"OK\"")) {
                        robotName = name;

                        System.out.println("\n" + GREEN + "╔══════════════════════════════════════════╗");
                        System.out.println("║       ROBOT DEPLOYED SUCCESSFULLY        ║");
                        System.out.println("╠══════════════════════════════════════════╣");
                        System.out.printf("║  Name    : %-29s ║\n", robotName);
                        System.out.printf("║  Model   : %-29s ║\n", cmdArgs[0]);
                        System.out.printf("║  Shields : %-29s ║\n", cmdArgs[1]);
                        System.out.printf("║  Shots   : %-29s ║\n", cmdArgs[2]);
                        System.out.println("╚══════════════════════════════════════════╝" + RESET);
                    }

                    displayResponse(response);

                } else {
                    System.out.println(RED + "Server link lost. Disconnected." + RESET);
                    break;
                }
            }

        } catch (Exception e) {
            System.err.println(RED + "System Error: " + e.getMessage() + RESET);
        }
    }

    public static void printInstructions() {
        System.out.println("\n" + BLUE + "╔══════════════════════════════════════════╗");
        System.out.println("║             TOY ROBOT CLIENT             ║");
        System.out.println("╚══════════════════════════════════════════╝" + RESET);

        System.out.println(CYAN + BOLD + "COMMAND INTERFACE SYSTEM" + RESET);
        System.out.println(WHITE + "------------------------------------------");
        System.out.println(GREEN + " launch                                " + RESET + " -> Open Preset Menu or type manually");
        System.out.println(" forward <steps>                       -> Advance robot forward");
        System.out.println(" back <steps>                          -> Move robot backward");
        System.out.println(" turn <left|right>                     -> Rotate orientation");
        System.out.println(" look                                  -> Scan surrounding environment");
        System.out.println(" fire                                  -> Discharge weapons system");
        System.out.println(" reload                                -> Replenish structural shots");
        System.out.println(" repair                                -> Execute shield self-repair");
        System.out.println(" state                                 -> Check diagnostic telemetry");
        System.out.println(RED + " quit / exit                           -> Terminate execution loop" + RESET);
        System.out.println(WHITE + "------------------------------------------");
        System.out.println(YELLOW + "[!] TIP: Use 'help' anytime to reprint instructions.\n" + RESET);
    }

    public static void displayResponse(String response) {
        System.out.println("\n" + BOLD + "[RECEIVING SERVER RESPONSE]" + RESET);

        if (response.contains("\"result\":\"OK\"")) {
            System.out.println("Status: " + GREEN + BOLD + "SUCCESS" + RESET);
        } else {
            System.out.println("Status: " + RED + BOLD + "ERROR" + RESET);
        }

        if (response.contains("\"message\"")) {
            String message = response.split("\"message\":\"")[1].split("\"")[0];
            System.out.println("Message: " + YELLOW + message + RESET);
        }

        if (response.contains("\"objects\"")) {
            System.out.println("\n" + CYAN + "┌──────────────────────────────────────────┐");
            System.out.println("│               RADAR SCAN                 │");
            System.out.println("└──────────────────────────────────────────┘" + RESET);

            String objectsBlock;
            try {
                objectsBlock = response.split("\"objects\":\\[")[1];
                objectsBlock = objectsBlock.substring(0, objectsBlock.indexOf("]"));
            } catch (Exception e) {
                objectsBlock = "";
            }

            if (objectsBlock.trim().isEmpty()) {
                System.out.println(GREEN + "  [CLEAR] No visible objects nearby. Sector clear." + RESET);
            } else {
                String[] splitEntries = objectsBlock.split("\\},\\s*\\{");

                boolean enemyFound = false;
                String enemyDirection = "";
                String enemyDistance = "";

                for (String raw : splitEntries) {
                    String entry = raw.replace("{", "").replace("}", "");
                    String direction = "";
                    String type = "";
                    String distance = "";

                    for (String field : entry.split(",")) {
                        String[] kv = field.split(":");
                        if (kv.length < 2) continue;
                        String key = kv[0].replace("\"", "").trim();
                        String val = kv[1].replace("\"", "").trim();

                        switch (key) {
                            case "direction" -> direction = val;
                            case "type"      -> type = val;
                            case "distance"  -> distance = val;
                        }
                    }

                    switch (type.toUpperCase()) {
                        case "ROBOT" -> {
                            System.out.println(RED + BOLD + "  [TARGET FOUND] -> " + RESET + YELLOW + direction + RESET + " at " + WHITE + BOLD + distance + RESET + " step(s)");
                            enemyFound = true;
                            enemyDirection = direction;
                            enemyDistance = distance;
                        }
                        case "EDGE" -> System.out.println(YELLOW + "  [WORLD EDGE]  -> " + RESET + direction + " at " + distance + " step(s)");
                        case "OBSTACLE", "MOUNTAIN" -> System.out.println(PURPLE + "  [MOUNTAIN]    -> " + RESET + direction + " at " + distance + " step(s)");
                        case "LAKE" -> System.out.println(BLUE + "  [LAKE]        -> " + RESET + direction + " at " + distance + " step(s)");
                        case "PIT" -> System.out.println(RED + BOLD + "  [DANGER: PIT]  -> " + RESET + RED + direction + " at " + distance + " step(s) - DO NOT ENTER!" + RESET);
                    }
                }

                if (enemyFound) {
                    System.out.println("\n" + RED + "┌──────────────────────────────────────────┐");
                    System.out.println("│            TACTICAL TARGETING            │");
                    System.out.println("└──────────────────────────────────────────┘" + RESET);
                    System.out.println("Enemy target verified " + YELLOW + enemyDirection + RESET + " at " + WHITE + BOLD + enemyDistance + RESET + " step(s)");
                    System.out.print(GREEN + BOLD + "RECOMMENDED ACTION: " + RESET);
                    switch (enemyDirection.toUpperCase()) {
                        case "NORTH" -> System.out.println(YELLOW + "Face NORTH then FIRE" + RESET);
                        case "SOUTH" -> System.out.println(YELLOW + "Face SOUTH then FIRE" + RESET);
                        case "EAST"  -> System.out.println(YELLOW + "Face EAST then FIRE" + RESET);
                        case "WEST"  -> System.out.println(YELLOW + "Face WEST then FIRE" + RESET);
                    }
                    System.out.println(RED + "────────────────────────────────────────────" + RESET);
                }
            }
        }

        boolean standardMetricsExist = response.contains("\"position\"") || response.contains("\"direction\"") || response.contains("\"shields\"") || response.contains("\"shots\"");
        if (standardMetricsExist) {
            String position = response.contains("\"position\"") ? response.split("\"position\":\\[")[1].split("]")[0] : "N/A";
            String direction = response.contains("\"direction\"") ? response.split("\"direction\":\"")[1].split("\"")[0] : "N/A";
            String shields = response.contains("\"shields\"") ? response.split("\"shields\":")[1].split("[,}]")[0] : "0";
            String shots = response.contains("\"shots\"") ? response.split("\"shots\":")[1].split("[,}]")[0] : "0";

            System.out.println("\n" + WHITE + "╠══ TELEMETRY DASHBOARD ══════════════════════════════════");
            System.out.printf("║  " + CYAN + "Position :" + RESET + " [%-11s]  |  " + CYAN + "Direction :" + RESET + " %-6s\n", position, direction);
            System.out.printf("║  " + GREEN + "Shields  :" + RESET + " %-13s  |  " + PURPLE + "Shots     :" + RESET + " %-6s\n", shields, shots);
            System.out.println(WHITE + "╚═════════════════════════════════════════════════════════" + RESET);
        }
        System.out.println();
    }

    public static String[] parseInput(String line) {
        return line.trim().split("\\s+");
    }
}