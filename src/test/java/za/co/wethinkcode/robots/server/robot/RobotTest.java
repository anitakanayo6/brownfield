package za.co.wethinkcode.robots.server.robot;

import org.junit.jupiter.api.Test;
import za.co.wethinkcode.robots.server.robot.Robot;
import za.co.wethinkcode.robots.server.robot.RobotStatus;
import za.co.wethinkcode.robots.world.Direction;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for the server-side Robot class.
 * Covers construction, movement, combat and state mapping.
 */

public class RobotTest {

    // Constructor tests
    @Test
    void initializeWithDefaultConstructor() {
        Robot robot = new Robot("Leo");

        assertEquals("Leo", robot.getName());
        assertEquals("shooter", robot.getMake());
        assertEquals(0, robot.getX());
        assertEquals(0, robot.getY());
        assertEquals(Direction.NORTH, robot.getDirection());
        assertEquals(RobotStatus.NORMAL, robot.getStatus());
        assertEquals(5, robot.getShields());
        assertEquals(5, robot.getShots());
    }

    @Test
    void initializeWithCustomValues() {
        Robot robot = new Robot("Robot2", "sniper", 3, 2);

        assertEquals("sniper", robot.getMake());
        assertEquals(3, robot.getShields());
        assertEquals(2, robot.getShots());
    }

    // Position tests
    @Test
    void setPositionCorrectly() {
        Robot robot = new Robot("Robot2");
        robot.setPosition(2, 3);

        assertEquals(2, robot.getX());
        assertEquals(3, robot.getY());
    }

    // Direction tests
    @Test
    void startAtZeroZeroFacingNorth() {
        Robot robot = new Robot("Leo");

        assertEquals(0, robot.getX());
        assertEquals(0, robot.getY());
        assertEquals(Direction.NORTH, robot.getDirection());
    }

    @Test
    void turnLeftFromNorthToWest() {
        Robot robot = new Robot("Leo");
        robot.turnLeft();

        assertEquals(Direction.WEST, robot.getDirection());
    }

    @Test
    void turnRightFromNorthToEast() {
        Robot robot = new Robot("Leo");
        robot.turnRight();

        assertEquals(Direction.EAST, robot.getDirection());
    }

    @Test
    void turnFullCycleRight() {
        Robot robot = new Robot("Leo");
        robot.turnRight();
        robot.turnRight();
        robot.turnRight();
        robot.turnRight();

        assertEquals(Direction.NORTH, robot.getDirection());
    }

    @Test
    void turnFullCycleLeft() {
        Robot robot = new Robot("Leo");
        robot.turnLeft();
        robot.turnLeft();
        robot.turnLeft();
        robot.turnLeft();

        assertEquals(Direction.NORTH, robot.getDirection());
    }

    // Status tests
    @Test
    void startRepairSetsStatusToRepair() {
        Robot robot = new Robot("Leo");
        robot.startRepair();

        assertEquals(RobotStatus.REPAIR, robot.getStatus());
    }

    @Test
    void startReloadSetsStatusToReload() {
        Robot robot = new Robot("Leo");
        robot.startReload();

        assertEquals(RobotStatus.RELOAD, robot.getStatus());
    }

    // Shield tests
    @Test
    void reduceShieldsWhenHit() {
        Robot robot = new Robot("Leo");
        robot.takeHit();

        assertEquals(4, robot.getShields());
    }

    @Test
    void notDieIfShieldsRemain() {
        Robot robot = new Robot("R1");
        boolean died = robot.takeHit();

        assertFalse(died);
        assertNotEquals(RobotStatus.DEAD, robot.getStatus());
    }

    @Test
    void dieWhenShieldsAreZero() {
        Robot robot = new Robot("R1", "shooter", 0, 5);
        boolean died = robot.takeHit();

        assertTrue(died);
        assertEquals(RobotStatus.DEAD, robot.getStatus());
    }

    @Test
    void shieldsNotNegative() {
        Robot robot = new Robot("R1", "shooter", 0, 5);
        robot.takeHit();

        assertEquals(RobotStatus.DEAD, robot.getStatus());
    }

    @Test
    void notExceedMaxShieldsAfterRepair() {
        Robot robot = new Robot("R1", "shooter", 3, 5);
        robot.repairFull();

        assertEquals(3, robot.getShields());
    }

    // Shot tests
    @Test
    void fireShotReducesShots() {
        Robot robot = new Robot("R1");
        robot.fireShot();

        assertEquals(4, robot.getShots());
    }

    @Test
    void notFireWhenNoShotsLeft() {
        Robot robot = new Robot("R1", "shooter", 5, 0);
        boolean fired = robot.fireShot();

        assertFalse(fired);
        assertEquals(0, robot.getShots());
    }

    @Test
    void maxShotsSetViaConstructor() {
        Robot robot = new Robot("R1", "shooter", 5, 10);

        assertEquals(10, robot.getMaxShots());
        assertEquals(10, robot.getShots());
    }

    @Test
    void maxShieldsSetViaConstructor() {
        Robot robot = new Robot("R1", "shooter", 3, 5);

        assertEquals(3, robot.getMaxShields());
        assertEquals(3, robot.getShields());
    }

    @Test
    void reloadToFull() {
        Robot robot = new Robot("R1");
        robot.fireShot();
        robot.reloadFull();

        assertEquals(robot.getMaxShots(), robot.getShots());
        assertEquals(RobotStatus.NORMAL, robot.getStatus());
    }

    @Test
    void notExceedMaxShotsAfterReload() {
        Robot robot = new Robot("R1", "shooter", 5, 3);
        robot.reloadFull();

        assertEquals(3, robot.getShots());
    }

    // State map tests
    @Test
    void returnCorrectStateMap() {
        Robot robot = new Robot("R1");
        Map<String, Object> state = robot.stateMap();

        assertArrayEquals(new int[]{0, 0}, (int[]) state.get("position"));
        assertEquals("NORTH", state.get("direction"));
        assertEquals(5, state.get("shields"));
        assertEquals(5, state.get("shots"));
        assertEquals("NORMAL", state.get("status"));
    }

    @Test
    void stateReflectsUpdatedPosition() {
        Robot robot = new Robot("R1");
        robot.setPosition(3, 4);
        Map<String, Object> state = robot.stateMap();

        assertArrayEquals(new int[]{3, 4}, (int[]) state.get("position"));
    }
}