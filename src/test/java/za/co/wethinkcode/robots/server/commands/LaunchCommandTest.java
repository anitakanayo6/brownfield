package za.co.wethinkcode.robots.server.commands;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import za.co.wethinkcode.robots.protocol.Response;
import za.co.wethinkcode.robots.server.robot.Robot;
import za.co.wethinkcode.robots.world.World;
import za.co.wethinkcode.robots.world.WorldConfig;

import static org.junit.jupiter.api.Assertions.*;

class LaunchCommandTest {

    private World world;

    @BeforeEach
    void setUp() throws Exception {

        WorldConfig config =
                new WorldConfig("src/main/resources/world-config.properties");

        world = new World(config);
    }

    @Test
    void execute_withInvalidArguments_returnsError() {

        LaunchCommand command =
                new LaunchCommand(
                        "HAL",
                        new String[]{"sniper"}
                );

        Response response =
                command.execute(null, world);

        assertEquals(
                "ERROR",
                response.getResult()
        );

        assertEquals(
                "Could not parse arguments",
                response.getData().get("message")
        );
    }

    @Test
    void execute_withDuplicateName_returnsError() {

        Robot existing =
                new Robot("HAL");

        world.addRobot("HAL", existing);

        LaunchCommand command =
                new LaunchCommand(
                        "HAL",
                        new String[]{"sniper", "5", "5"}
                );

        Response response =
                command.execute(null, world);

        assertEquals(
                "ERROR",
                response.getResult()
        );

        assertEquals(
                "Too many of you in this world",
                response.getData().get("message")
        );
    }

    @Test
    void execute_launchesRobotSuccessfully() {

        LaunchCommand command =
                new LaunchCommand(
                        "HAL",
                        new String[]{"sniper", "5", "5"}
                );

        Response response =
                command.execute(null, world);

        assertEquals(
                "OK",
                response.getResult()
        );

        assertNotNull(
                response.getData().get("position")
        );

        assertNotNull(
                response.getData().get("visibility")
        );

        assertNotNull(
                response.getData().get("reload")
        );

        assertNotNull(
                response.getData().get("repair")
        );

        assertEquals(
                5,
                response.getData().get("shields")
        );
    }

    @Test
    void execute_whenWorldCannotAddRobot_returnsError() {

        for (int i = 0; i < 1000; i++) {

            Robot r =
                    new Robot("R" + i);

            world.addRobot("R" + i, r);
        }

        LaunchCommand command =
                new LaunchCommand(
                        "NEWBOT",
                        new String[]{"sniper", "5", "5"}
                );

        Response response =
                command.execute(null, world);

        assertEquals(
                "ERROR",
                response.getResult()
        );
    }
}