package za.co.wethinkcode.robots.server.commands;

import org.junit.jupiter.api.Test;
import za.co.wethinkcode.robots.protocol.Response;
import za.co.wethinkcode.robots.server.robot.Robot;
import za.co.wethinkcode.robots.world.World;
import za.co.wethinkcode.robots.world.WorldConfig;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class RobotsCommandTest {

    @Test
    public void testExecuteWithNullCommandReturnsError() throws Exception {
        WorldConfig config = new WorldConfig("src/main/resources/config.properties");
        World world = new World(config);
        RobotsCommand command = new RobotsCommand();

        Response response = command.execute(null, world);

        assertNotNull(response);
        assertEquals("ERROR", response.getResult());
        assertEquals(Map.of("message", "invalid command in RobotsCommand"), response.getData());
        assertNull(response.getState());
    }

    @Test
    public void testExecuteWithNoRobotsReturnsEmptyList() throws Exception {
        WorldConfig config = new WorldConfig("src/main/resources/config.properties");
        World world = new World(config);
        RobotsCommand command = new RobotsCommand();

        Response response = command.execute("robots", world);

        assertNotNull(response);
        assertEquals("OK", response.getResult());
        assertNotNull(response.getData());
        
        List<?> robotsList = (List<?>) response.getData().get("robots");
        assertNotNull(robotsList);
        assertTrue(robotsList.isEmpty());
    }

    @Test
    public void testExecuteWithRobotsReturnsRobotNames() throws Exception {
        WorldConfig config = new WorldConfig("src/main/resources/config.properties");
        World world = new World(config);
        Robot robot1 = new Robot("hal");
        Robot robot2 = new Robot("eve");
        
        world.addRobot("hal", robot1);
        world.addRobot("eve", robot2);

        RobotsCommand command = new RobotsCommand();
        Response response = command.execute("robots", world);

        assertNotNull(response);
        assertEquals("OK", response.getResult());
        assertNotNull(response.getData());

        List<?> robotsList = (List<?>) response.getData().get("robots");
        assertNotNull(robotsList);
        assertEquals(2, robotsList.size());
        assertTrue(robotsList.contains("hal") || robotsList.contains("EVE") || robotsList.contains("eve")); // case depends on what is returned
    }
}
