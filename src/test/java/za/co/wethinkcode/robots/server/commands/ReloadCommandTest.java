package za.co.wethinkcode.robots.server.commands;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import za.co.wethinkcode.robots.protocol.Response;
import za.co.wethinkcode.robots.server.robot.Robot;
import za.co.wethinkcode.robots.world.World;
import za.co.wethinkcode.robots.world.WorldConfig;

import static org.junit.jupiter.api.Assertions.*;

class ReloadCommandTest {

    private World world;
    private Robot robot;

    @BeforeEach
    void setUp() throws Exception {

        WorldConfig config =
                new WorldConfig("src/main/resources/world-config.properties");

        world = new World(config);

        robot =
                new Robot("HAL", "sniper", 5, 5);
    }

    @Test
    void execute_reloadsRobot_returnsDone() {

        robot.fireShot();
        robot.fireShot();

        assertEquals(
                3,
                robot.getShots()
        );

        ReloadCommand command =
                new ReloadCommand();

        Response response =
                command.execute(robot, world);

        assertEquals(
                "OK",
                response.getResult()
        );

        assertEquals(
                "Done",
                response.getData().get("message")
        );

        assertEquals(
                5,
                robot.getShots()
        );
    }
}