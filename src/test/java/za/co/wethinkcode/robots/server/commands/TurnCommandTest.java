package za.co.wethinkcode.robots.server.commands;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import za.co.wethinkcode.robots.protocol.Response;
import za.co.wethinkcode.robots.server.robot.Robot;
import za.co.wethinkcode.robots.world.Direction;
import za.co.wethinkcode.robots.world.World;
import za.co.wethinkcode.robots.world.WorldConfig;

import static org.junit.jupiter.api.Assertions.*;

class TurnCommandTest {

    private World world;
    private Robot robot;

    @BeforeEach
    void setUp() throws Exception {

        WorldConfig config =
                new WorldConfig("src/main/resources/config.properties");

        world = new World(config);

        robot = new Robot(
                "HAL",
                "sniper",
                5,
                5
        );
    }

    @Test
    void execute_turnLeft_changesDirection() {

        robot.setDirection(Direction.NORTH);

        TurnCommand command =
                new TurnCommand(new String[]{"left"});

        Response response =
                command.execute(robot, world);

        assertEquals(
                Direction.WEST,
                robot.getDirection()
        );

        assertEquals(
                "OK",
                response.getResult()
        );
    }

    @Test
    void execute_turnRight_changesDirection() {

        robot.setDirection(Direction.NORTH);

        TurnCommand command =
                new TurnCommand(new String[]{"right"});

        Response response =
                command.execute(robot, world);

        assertEquals(
                Direction.EAST,
                robot.getDirection()
        );

        assertEquals(
                "OK",
                response.getResult()
        );
    }

    @Test
    void execute_invalidArgument_returnsError() {

        TurnCommand command =
                new TurnCommand(new String[]{"banana"});

        Response response =
                command.execute(robot, world);

        assertEquals(
                "ERROR",
                response.getResult()
        );
    }

    @Test
    void execute_nullArguments_returnsError() {

        TurnCommand command =
                new TurnCommand(null);

        Response response =
                command.execute(robot, world);

        assertEquals(
                "ERROR",
                response.getResult()
        );
    }

    @Test
    void execute_emptyArguments_returnsError() {

        TurnCommand command =
                new TurnCommand(new String[]{});

        Response response =
                command.execute(robot, world);

        assertEquals(
                "ERROR",
                response.getResult()
        );
    }
}