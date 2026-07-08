package za.co.wethinkcode.robots.server.commands;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import za.co.wethinkcode.robots.protocol.Response;
import za.co.wethinkcode.robots.server.robot.Robot;
import za.co.wethinkcode.robots.world.Direction;
import za.co.wethinkcode.robots.world.World;
import za.co.wethinkcode.robots.world.WorldConfig;

import static org.junit.jupiter.api.Assertions.*;

class BackCommandTest {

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
    }

    @Test
    void execute_backFacingNorth_movesSouth() {

        robot.setDirection(Direction.NORTH);

        BackCommand command =
                new BackCommand(new String[]{"5"});

        command.execute(robot, world);

        assertEquals(0, robot.getX());
        assertEquals(-5, robot.getY());
    }

    @Test
    void execute_backFacingSouth_movesNorth() {

        robot.setDirection(Direction.SOUTH);

        BackCommand command =
                new BackCommand(new String[]{"5"});

        command.execute(robot, world);

        assertEquals(0, robot.getX());
        assertEquals(5, robot.getY());
    }

    @Test
    void execute_backFacingEast_movesWest() {

        robot.setDirection(Direction.EAST);

        BackCommand command =
                new BackCommand(new String[]{"5"});

        command.execute(robot, world);

        assertEquals(-5, robot.getX());
        assertEquals(0, robot.getY());
    }

    @Test
    void execute_backFacingWest_movesEast() {

        robot.setDirection(Direction.WEST);

        BackCommand command =
                new BackCommand(new String[]{"5"});

        command.execute(robot, world);

        assertEquals(5, robot.getX());
        assertEquals(0, robot.getY());
    }

    @Test
    void execute_missingArgument_returnsError() {

        BackCommand command =
                new BackCommand(new String[]{});

        Response response =
                command.execute(robot, world);

        assertEquals("ERROR", response.getResult());
    }

    @Test
    void execute_invalidNumber_throwsException() {

        BackCommand command =
                new BackCommand(new String[]{"abc"});

        assertThrows(
                NumberFormatException.class,
                () -> command.execute(robot, world)
        );
    }
        @Test
        void execute_withNoArguments_returnsError() {

            BackCommand command =
                    new BackCommand(new String[]{});

            Response response =
                    command.execute(robot, world);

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
        void execute_movesBackSuccessfully_returnsDone() {

            robot.setPosition(0, 0);

            BackCommand command =
                    new BackCommand(new String[]{"1"});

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
        }
        @Test
        void execute_whenBlocked_returnsObstructed() {

            robot.setPosition(0, -100);

            BackCommand command =
                    new BackCommand(new String[]{"10"});

            Response response =
                    command.execute(robot, world);

            assertEquals(
                    "Obstructed",
                    response.getData().get("message")
            );
        }
        @Test
        void execute_whenRobotDies_returnsFell() {

            robot.die();

            BackCommand command =
                    new BackCommand(new String[]{"1"});

            Response response =
                    command.execute(robot, world);

            assertEquals(
                    "Fell",
                    response.getData().get("message")
            );
        }
    }
