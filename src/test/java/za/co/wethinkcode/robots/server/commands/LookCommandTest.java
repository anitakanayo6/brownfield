package za.co.wethinkcode.robots.server.commands;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import za.co.wethinkcode.robots.protocol.Response;
import za.co.wethinkcode.robots.server.robot.Robot;
import za.co.wethinkcode.robots.world.World;
import za.co.wethinkcode.robots.world.WorldConfig;

import java.util.List;


import static org.junit.jupiter.api.Assertions.*;

class LookCommandTest {

    private World world;
    private Robot robot;

    @BeforeEach
    void setUp() throws Exception {

        WorldConfig config =
                new WorldConfig("src/main/resources/world-config.properties");

        world = new World(config);

        robot = new Robot("HAL");

        world.addRobot("HAL", robot);
    }

    @Test
    void execute_returnsObjectsList() {

        LookCommand command =
                new LookCommand();

        Response response =
                command.execute(robot, world);

        assertEquals(
                "OK",
                response.getResult()
        );

        assertNotNull(
                response.getData().get("objects")
        );
    }

    @Test
    void execute_returnsRobotState() {

        LookCommand command =
                new LookCommand();

        Response response =
                command.execute(robot, world);

        assertNotNull(
                response.getState()
        );
    }

    @Test
    void execute_objectsIsAList() {

        LookCommand command =
                new LookCommand();

        Response response =
                command.execute(robot, world);

        Object objects =
                response.getData().get("objects");

        assertTrue(objects instanceof List);
    }
}