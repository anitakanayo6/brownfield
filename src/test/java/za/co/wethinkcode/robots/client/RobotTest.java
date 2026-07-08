package za.co.wethinkcode.robots.client;

import org.junit.jupiter.api.Test;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RobotTest {

    @Test
    void constructor_setsValuesCorrectly() {

        Robot robot = new Robot("HAL", "sniper");

        assertEquals("HAL", robot.getName());
        assertEquals("sniper", robot.getMake());
    }
    @Test
    void updateState_updatesRobotValues() {

        Robot robot = new Robot("HAL", "sniper");

        robot.updateState(java.util.Map.of(
                "position", List.of(5, -3),
                "direction", "NORTH",
                "status", "NORMAL",
                "shields", 3,
                "shots", 5
        ));

        assertEquals(5, robot.getX());
        assertEquals(-3, robot.getY());
        assertEquals("NORTH", robot.getDirection());
        assertEquals("NORMAL", robot.getStatus());
        assertEquals(3, robot.getShields());
        assertEquals(5, robot.getShots());
    }
    @Test
    void toString_returnsRobotInformation() {

        Robot robot = new Robot("HAL", "sniper");

        String result = robot.toString();

        assertTrue(result.contains("HAL"));
    }

    @Test
    void robot_isNotDeadByDefault() {

        Robot robot = new Robot("HAL", "sniper");

        assertFalse(robot.isDead());
    }
}