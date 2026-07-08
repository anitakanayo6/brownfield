package za.co.wethinkcode.robots.server.commands;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import za.co.wethinkcode.robots.protocol.Response;
import za.co.wethinkcode.robots.server.robot.Robot;
import za.co.wethinkcode.robots.world.Direction;
import za.co.wethinkcode.robots.world.World;
import za.co.wethinkcode.robots.world.WorldConfig;

import static org.junit.jupiter.api.Assertions.*;

class FireCommandTest {

    private World world;
    private Robot shooter;

    @BeforeEach
    void setUp() throws Exception {

        WorldConfig config =
                new WorldConfig("src/main/resources/config.properties");

        world = new World(config);

        shooter = new Robot(
                "HAL",
                "sniper",
                5,
                5
        );
    }
    @Test
    void execute_noShotsLeft_returnsMessage() {

        while (shooter.fireShot()) {
            System.out.print("");
        }

        FireCommand command =
                new FireCommand();

        Response response =
                command.execute(shooter, world);

        assertEquals(
                "OK",
                response.getResult()
        );

        assertEquals(
                "No shots left",
                response.getData().get("message")
        );
    }

    @Test
    void execute_whenNothingHit_returnsMiss() {

        FireCommand command =
                new FireCommand();

        Response response =
                command.execute(shooter, world);

        assertEquals(
                "OK",
                response.getResult()
        );

        assertEquals(
                "Miss",
                response.getData().get("message")
        );
    }

    @Test
    void execute_hitRobot_returnsHitResponse() {

        Robot shooter =
                new Robot("HAL", "sniper", 5, 5);

        Robot target =
                new Robot("ENEMY", "sniper", 1, 5);

        shooter.setPosition(0, 0);
        shooter.setDirection(Direction.NORTH);
        target.setPosition(0, 1);

        world.addRobot("HAL", shooter);
        world.addRobot("ENEMY", target);

        shooter.setPosition(0, 0);
        shooter.setDirection(Direction.NORTH);
        target.setPosition(0, 1);

        FireCommand command =
                new FireCommand();

        Response response =
                command.execute(shooter, world);

        assertEquals(
                "OK",
                response.getResult()
        );

        assertEquals(
                "Hit",
                response.getData().get("message")
        );

        assertEquals(
                "ENEMY",
                response.getData().get("robot")
        );

        assertNotNull(
                response.getData().get("distance")
        );

        assertNotNull(
                response.getData().get("state")
        );
    }
}