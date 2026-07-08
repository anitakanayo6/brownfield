package za.co.wethinkcode.robots.server;

import za.co.wethinkcode.robots.protocol.Parser;
import za.co.wethinkcode.robots.protocol.Request;
import za.co.wethinkcode.robots.protocol.Response;
import za.co.wethinkcode.robots.world.World;

import java.io.*;
import java.net.Socket;
import java.util.Map;

/**
 * Handles communication between a connected client and the server.
 * Reads requests, routes them, and sends back responses.
 */
public class ClientHandler implements Runnable {

    private final Socket client;
    private final World world;
    private final CommandRouter router;
    private String robotName = null; // track which robot the client owns
    public ClientHandler(Socket client, World world) {
        this.client = client;
        this.world = world;
        this.router = new CommandRouter();
    }

    public void sendMessage(String message) {
        try {
            PrintWriter out = new PrintWriter(client.getOutputStream(), true);
            out.println(Response.ok(Map.of("message", message), null).toJson());
            out.flush();
        } catch (IOException e) {
            System.out.println("Error sending message to client: " + e.getMessage());
        }
    }

    @Override
    public void run() {

        System.out.println("Client connected: " + client.getInetAddress());

        try (
                BufferedReader in = new BufferedReader(
                        new InputStreamReader(client.getInputStream())
                );
                PrintWriter out = new PrintWriter(client.getOutputStream(), true)
        ) {

            String line;

            while ((line = in.readLine()) != null) {

                try {
                    Request request = Parser.fromJson(line);

                    String command = request.getCommand();
                    if (command != null) {
                        command = command.trim().toLowerCase();
                    }

                    Response response = router.routeRequest(request, world);

                    // track the robot name after successful launch
                    if("launch".equals(command) && response.getResult().equals("OK")) {
                        robotName = request.getRobotName();
                    }

                    out.println(response.toJson());
                    out.flush();

                    if ("exit".equals(command)) {
                        break;
                    }

                } catch (Exception e) {

                    out.println(
                            "{\"result\":\"ERROR\",\"message\":\"" + e.getMessage() + "\"}"
                    );

                    System.out.println("Client error: " + e.getMessage());
                }
            }

        } catch (Exception e) {
            System.out.println("Client connection error: " + e.getMessage());
        } finally {
            // remove robot from world when client disconnects
            if(robotName != null) {
                world.removeRobot(robotName);
                System.out.println("Remove robot: " + robotName + "from world.");
            }

            Server.removeClientHandler(this);

            try {
                client.close();
            } catch (IOException ignored) {
            }
            try {
                client.close();
            } catch (IOException ignored) {}
        }
    }
}


