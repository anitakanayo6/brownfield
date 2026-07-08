package za.co.wethinkcode.robots.server;

import za.co.wethinkcode.robots.world.World;
import za.co.wethinkcode.robots.world.WorldConfig;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Core server for the Robot World application.
 *
 * Responsibilities:
 * - Starts and manages the server lifecycle
 * - Accepts incoming client connections
 * - Maintains a shared World instance
 * - Provides a CLI for server-side control
 *
 * The server runs two main flows:
 * - A background thread for handling clients
 * - A main thread for CLI interaction
 */
public class Server {

    public ServerSocket serverSocket;
    public final AtomicBoolean running = new AtomicBoolean(true);
    private World world;

    // Terminal colour constants used for CLI output
    private static final String RESET = "\033[0m";
    private static final String GREEN = "\033[92m";
    private static final String GOLD = "\033[33m";
    private static final String BOLD = "\033[1m";

    // Maximum number of clients allowed to connect simultaneously
    private static int maxClients;

    // Tracks all active client handlers for lifecycle management
    private static final List<ClientHandler> clientHandlers = new ArrayList<>();

    /**
     * Application entry point.
     * Creates and starts a new Server instance.
     */
    public static void main(String[] args) {
        new Server().start();
    }

    /**
     * Starts the server.
     *
     * Flow:
     * - Prints startup banner
     * - Prompts for port and max clients
     * - Initializes the world from config
     * - Opens a ServerSocket on the chosen port
     * - Starts the client-acceptance thread
     * - Hands control to the CLI loop
     */

    public void start() {
        start("src/main/resources/world-config.properties");
    }
    public void start(String configPath) {
        Scanner scanner = new Scanner(System.in);

        printBanner();

        int port = 5000;
        maxClients = 5;

        try {
            world = new World(new WorldConfig(configPath));
            serverSocket = new ServerSocket(port);

            System.out.println(GOLD + "\nSERVER: listening on port " + port + RESET);
            printServerReady();

            // Run client acceptance on a background thread so the CLI stays responsive
            new Thread(this::acceptClients).start();

            ServerCli.run(running, world, this, scanner);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Accepts incoming client connections in a loop.
     *
     * Each accepted connection gets its own {@link ClientHandler} running
     * on a dedicated thread. If the server is at capacity, the client
     * receives a rejection message and the socket is closed.
     */
    public void acceptClients() {

        while (running.get()) {
            try {
                Socket client = serverSocket.accept();
                ClientHandler clientHandler = new ClientHandler(client, world);

                if (clientHandlers.size() >= maxClients) {
                    // Server is full — notify the client and close the connection
                    clientHandler.sendMessage("Server is full. Try again later.");
                    client.close();
                    System.out.println(RESET + "World can no longer accept connections" + RESET);
                    continue;
//                    make this to continue cause the break is making the server stop the minate it reached the limit
                }



                System.out.println(GREEN + "CONNECT: " + client.getInetAddress() + RESET);

                clientHandlers.add(clientHandler);
//                refactor: welcome message commented
//                clientHandler.sendMessage("WELCOME TO ROBOT WORLD SERVER");
                new Thread(clientHandler).start();

            } catch (IOException ignored) {
                // Expected when the server socket is closed during shutdown
            }
        }
    }

    /**
     * Displays the server-ready message after startup.
     * Includes a prompt hint for the CLI commands.
     */
    private void printServerReady() {

        System.out.println(GOLD + """
═══════════════════════════════════════════════
SERVER READY
───────────────────────────────────────────────
type 'help' for commands
═══════════════════════════════════════════════
""" + RESET);
    }

    /**
     * Prints the ASCII startup banner.
     * Purely cosmetic — does not affect server logic.
     */
    private void printBanner() {

        System.out.println(GREEN + BOLD + """
═══════════════════════════════════════════════
██████╗  ██████╗ ██████╗  ██████╗ ████████╗
██╔══██╗██╔═══██╗██╔══██╗██╔═══██╗╚══██╔══╝
██████╔╝██║   ██║██████╔╝██║   ██║   ██║
██╔══██╗██║   ██║██╔══██╗██║   ██║   ██║
██║  ██║╚██████╔╝██████╔╝╚██████╔╝   ██║
╚═╝  ╚═╝ ╚═════╝ ╚═════╝  ╚═════╝    ╚═╝

██╗    ██╗ ██████╗ ██████╗ ██╗     ██████╗
██║    ██║██╔═══██╗██╔══██╗██║     ██╔══██╗
██║ █╗ ██║██║   ██║██████╔╝██║     ██║  ██║
██║███╗██║██║   ██║██╔══██╗██║     ██║  ██║
╚███╔███╔╝╚██████╔╝██║  ██║███████╗██████╔╝
 ╚══╝╚══╝  ╚═════╝ ╚═╝  ╚═╝╚══════╝╚═════╝

            ROBOT WORLD SERVER
═══════════════════════════════════════════════
""" + RESET);
    }

    /**
     * Prompts the user to enter a port number.
     * Defaults to 6040 if no input is given.
     *
     * @param scanner the input scanner
     * @return the chosen port number
     */
    private int askPort(Scanner scanner) {
        System.out.print(GOLD + "\nENTER PORT[6040 - default]: " + RESET);
        String input = scanner.nextLine();
        if (input.trim().isEmpty()) {
            return 6040;
        }
        return Integer.parseInt(input.trim());
    }

    /**
     * Prompts the user to enter the maximum number of clients.
     * Defaults to 10 if no input is given.
     *
     * @param scanner the input scanner
     * @return the chosen client limit
     */
    private int askMaxClients(Scanner scanner) {
        System.out.print(GOLD + "\nENTER MAX CLIENTS[10 - default]: " + RESET);
        String input = scanner.nextLine();
        if (input.trim().isEmpty()) {
            return 10;
        }
        return Integer.parseInt(input.trim());
    }

    /**
     * Stops the server safely.
     *
     * - Sets the running flag to false to stop the accept loop
     * - Closes the server socket to unblock any waiting accept() call
     */
    public void stop() {
        running.set(false);

        try {
            if (serverSocket != null) serverSocket.close();
        } catch (IOException ignored) {}

        System.out.println("Server stopped.");
    }

    /**
     * Returns the active world instance shared across all client handlers.
     *
     * @return the current {@link World}
     */
    public World getWorld() {
        return world;
    }

    public static void removeClientHandler(ClientHandler handler) {
        clientHandlers.remove(handler);
    }
}