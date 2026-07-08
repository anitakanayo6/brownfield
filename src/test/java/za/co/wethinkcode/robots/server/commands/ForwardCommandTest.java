package za.co.wethinkcode.robots.server.commands;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import za.co.wethinkcode.robots.protocol.Response;
import za.co.wethinkcode.robots.server.robot.Robot;
import za.co.wethinkcode.robots.world.World;
import za.co.wethinkcode.robots.world.WorldConfig;

import static org.junit.jupiter.api.Assertions.*;

class ForwardCommandTest {

    private World world;
    private Robot robot;

    @BeforeEach
    void setUp() throws Exception {
        WorldConfig config =
                new WorldConfig("src/main/resources/world-config.properties");

        world = new World(config);
        robot = new Robot("HAL");

        world.addRobot("HAL", robot);

        robot.setPosition(0, 0);

        world.addRobot("HAL", robot);
    }

    @Test
    void execute_validForward_movesRobotForward() {

        ForwardCommand command = new ForwardCommand(new String[]{"5"});

        Response response = command.execute(robot, world);

        assertEquals("OK", response.getResult());

        assertEquals(0, robot.getX());
        assertEquals(5, robot.getY());
    }

    @Test
    void execute_invalidSteps_returnsError() {

        ForwardCommand command = new ForwardCommand(new String[]{"abc"});

        Response response = command.execute(robot, world);

        assertEquals("ERROR", response.getResult());
    }
}