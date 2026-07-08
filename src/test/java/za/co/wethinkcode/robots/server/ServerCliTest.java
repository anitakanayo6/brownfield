package za.co.wethinkcode.robots.server;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import za.co.wethinkcode.robots.protocol.Request;
import za.co.wethinkcode.robots.protocol.Response;
import za.co.wethinkcode.robots.server.robot.Robot;
import za.co.wethinkcode.robots.world.World;
import za.co.wethinkcode.robots.world.WorldConfig;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.lang.reflect.Field;
import java.util.Scanner;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.*;

public class ServerCliTest {

    private World world;
    private CommandRouter router;
    private final PrintStream originalOut = System.out;
    private final ByteArrayOutputStream capturedOut = new ByteArrayOutputStream();

    @BeforeEach
    void setUp() throws Exception {
        WorldConfig config =
                new WorldConfig("src/main/resources/config.properties");

        world = new World(config);
        router = new CommandRouter();
        System.setOut(new PrintStream(capturedOut));
    }

    @AfterEach
    void tearDown() {
        System.setOut(originalOut);
    }

    private AtomicBoolean getRunningField(Server server) throws Exception {
        Field field = Server.class.getDeclaredField("running");
        field.setAccessible(true);
        return (AtomicBoolean) field.get(server);
    }

    @Test
    void unknownCommandReturnsError() {
        Request request = new Request(
                "hal",
                "unknown",
                new String[]{}
        );

        Response response = router.routeRequest(request, world);

        assertEquals("ERROR", response.getResult());
    }

    @Test
    void launchCommandReturnsResponse() {
        Request request = new Request(
                "hal",
                "launch",
                new String[]{"sniper", "5", "5"}
        );

        Response response = router.routeRequest(request, world);

        assertNotNull(response);
    }

    @Test
    void responseCanConvertToJson() {
        Request request = new Request(
                "hal",
                "launch",
                new String[]{"sniper", "5", "5"}
        );

        Response response = router.routeRequest(request, world);

        assertNotNull(response.toJson());
    }

    // --- ServerCli.run tests ---

    @Test
    void testServerCliHelpCommand() throws Exception {
        Server server = new Server();
        AtomicBoolean running = getRunningField(server);

        // Input "help", then "quit" to exit the loop
        String inputs = "help\nquit\n";
        Scanner scanner = new Scanner(new ByteArrayInputStream(inputs.getBytes()));

        ServerCli.run(running, world, server, scanner);

        String output = capturedOut.toString();
        assertTrue(output.contains("commands:"));
        assertTrue(output.contains("help    → show commands"));
        assertTrue(output.contains("robots  → list connected robots"));
        assertTrue(output.contains("dump    → show world state"));
        assertTrue(output.contains("quit    → stop server"));

        // Verify server is stopped (running flag set to false)
        assertFalse(running.get());
    }

    @Test
    void testServerCliRobotsCommandEmpty() throws Exception {
        Server server = new Server();
        AtomicBoolean running = getRunningField(server);

        String inputs = "robots\nquit\n";
        Scanner scanner = new Scanner(new ByteArrayInputStream(inputs.getBytes()));

        ServerCli.run(running, world, server, scanner);

        String output = capturedOut.toString();
        assertTrue(output.contains("(no robots)"));
        assertFalse(running.get());
    }

    @Test
    void testServerCliRobotsCommandWithRobots() throws Exception {
        Server server = new Server();
        AtomicBoolean running = getRunningField(server);

        Robot robot = new Robot("bender");
        world.addRobot("bender", robot);

        String inputs = "robots\nquit\n";
        Scanner scanner = new Scanner(new ByteArrayInputStream(inputs.getBytes()));

        ServerCli.run(running, world, server, scanner);

        String output = capturedOut.toString();
        assertTrue(output.contains("bender"));
        assertFalse(output.contains("(no robots)"));
        assertFalse(running.get());
    }

    @Test
    void testServerCliDumpCommand() throws Exception {
        Server server = new Server();
        AtomicBoolean running = getRunningField(server);

        String inputs = "dump\nquit\n";
        Scanner scanner = new Scanner(new ByteArrayInputStream(inputs.getBytes()));

        ServerCli.run(running, world, server, scanner);

        String output = capturedOut.toString();
        assertTrue(output.contains("World ")); // should contain dump details
        assertFalse(running.get());
    }

    @Test
    void testServerCliUnknownCommand() throws Exception {
        Server server = new Server();
        AtomicBoolean running = getRunningField(server);

        String inputs = "unknown\nquit\n";
        Scanner scanner = new Scanner(new ByteArrayInputStream(inputs.getBytes()));

        ServerCli.run(running, world, server, scanner);

        String output = capturedOut.toString();
        assertTrue(output.contains("unknown command (type 'help')"));
        assertFalse(running.get());
    }
}