package za.co.wethinkcode.robots.server.commands;

import org.junit.jupiter.api.Test;
import za.co.wethinkcode.robots.protocol.Response;
import za.co.wethinkcode.robots.server.robot.Robot;
import za.co.wethinkcode.robots.world.World;
import za.co.wethinkcode.robots.world.WorldConfig;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class QuitCommandTest {

    @Test
    public void testExecuteRemovesRobotAndReturnsOk() throws Exception {
        WorldConfig config = new WorldConfig("src/main/resources/config.properties");
        World world = new World(config);
        Robot robot = new Robot("hal");
        
        // Add robot to world
        assertTrue(world.addRobot("hal", robot));
        assertNotNull(world.getRobot("hal"));

        QuitCommand command = new QuitCommand("hal");
        Response response = command.execute(robot, world);

        assertNotNull(response);
        assertEquals("OK", response.getResult());
        assertEquals(Map.of("message", "Bye"), response.getData());
        
        // Deep assert the state map because it contains arrays which can't be compared directly using map equals
        Map<String, Object> state = response.getState();
        assertNotNull(state);
        assertEquals("NORTH", state.get("direction"));
        assertEquals(5, state.get("shields"));
        assertEquals(5, state.get("shots"));
        assertEquals("NORMAL", state.get("status"));
        
        int[] position = (int[]) state.get("position");
        assertArrayEquals(new int[]{robot.getX(), robot.getY()}, position);

        // Verify robot was removed
        assertNull(world.getRobot("hal"));
    }
}
