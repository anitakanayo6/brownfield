package za.co.wethinkcode.robots.server;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import za.co.wethinkcode.robots.server.robot.Robot;
import za.co.wethinkcode.robots.world.World;
import za.co.wethinkcode.robots.world.WorldConfig;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;

import static org.junit.jupiter.api.Assertions.*;

public class ServerConsoleTest {

    private final InputStream originalIn = System.in;
    private final PrintStream originalOut = System.out;
    private final ByteArrayOutputStream capturedOut = new ByteArrayOutputStream();

    @BeforeEach
    public void setUp() {
        System.setOut(new PrintStream(capturedOut));
    }

    @AfterEach
    public void tearDown() {
        System.setIn(originalIn);
        System.setOut(originalOut);
    }

    @Test
    public void testServerConsoleWorkflow() throws Exception {
        WorldConfig config = new WorldConfig("src/main/resources/config.properties");
        World world = new World(config);

        // Input sequence: robots, dump, empty line, unknown command.
        // NO 'quit' is included to prevent System.exit(0) from terminating JUnit!
        String inputs = "robots\ndump\n\nunknown_cmd\n";
        System.setIn(new ByteArrayInputStream(inputs.getBytes()));

        ServerConsole console = new ServerConsole(world);
        // This will block/run until the stream is exhausted (readLine returns null)
        console.run();

        String output = capturedOut.toString();

        // Assert initial prompt and command results
        assertTrue(output.contains("Console ready. Commands: robots, dump, quit"));
        assertTrue(output.contains("(no robots)"));
        assertTrue(output.contains("World ")); // from dumpString()
        assertTrue(output.contains("Unknown: unknown_cmd"));
    }

    @Test
    public void testServerConsoleRobotsExist() throws Exception {
        WorldConfig config = new WorldConfig("src/main/resources/config.properties");
        World world = new World(config);
        Robot robot = new Robot("terminator");
        world.addRobot("terminator", robot);

        String inputs = "robots\n";
        System.setIn(new ByteArrayInputStream(inputs.getBytes()));

        ServerConsole console = new ServerConsole(world);
        console.run();

        String output = capturedOut.toString();
        assertTrue(output.contains("terminator"));
        assertFalse(output.contains("(no robots)"));
    }
}
