package za.co.wethinkcode.robots.world;

import org.junit.jupiter.api.Test;

import za.co.wethinkcode.robots.world.Obstacle;

import static org.junit.jupiter.api.Assertions.*;

/** Tests for Obstacle. */
public class ObstacleTest {

    @Test
    void blocksInsideRectangle() {
        Obstacle obstacle = new Obstacle(1, 5, 5, 10);

        assertTrue(obstacle.blocksPosition(3, 6));
    }

    @Test
    void blocksOnEdge() {
        Obstacle o = new Obstacle(1, 1, 3, 3, Obstacle.Type.MOUNTAIN);
        assertTrue(o.blocksPosition(1, 1));
        assertTrue(o.blocksPosition(3, 3));
    }

    @Test
    void doesNotBlockOutside() {
        Obstacle o = new Obstacle(1, 1, 3, 3, Obstacle.Type.MOUNTAIN);
        assertFalse(o.blocksPosition(0, 0));
        assertFalse(o.blocksPosition(4, 4));
    }

    @Test
    void normalisesReversedCorners() {
        Obstacle obstacle = new Obstacle(5, 5, 1, 1);

        assertEquals(1, obstacle.getTopLeftX());
        assertEquals(1, obstacle.getTopLeftY());
        assertEquals(5, obstacle.getBottomRightX());
        assertEquals(5, obstacle.getBottomRightY());
    }

    @Test
    void mountainBlocksSight() {
        assertTrue(new Obstacle(0, 0, 0, 0, Obstacle.Type.MOUNTAIN).blocksSight());
    }

    @Test
    void lakeDoesNotBlockSight() {
        assertFalse(new Obstacle(0, 0, 0, 0, Obstacle.Type.LAKE).blocksSight());
    }

    @Test
    void pitDoesNotBlockSight() {
        assertFalse(new Obstacle(0, 0, 0, 0, Obstacle.Type.PIT).blocksSight());
    }

    @Test
    void pitIsDeadly() {
        assertTrue(new Obstacle(0, 0, 0, 0, Obstacle.Type.PIT).isDeadly());
    }

    @Test
    void mountainNotDeadly() {
        assertFalse(new Obstacle(0, 0, 0, 0, Obstacle.Type.MOUNTAIN).isDeadly());
    }

    @Test
    void lakeNotDeadly() {
        assertFalse(new Obstacle(0, 0, 0, 0, Obstacle.Type.LAKE).isDeadly());
    }

    @Test
    void legacyConstructorDefaultsToMountain() {
        Obstacle o = new Obstacle(0, 0, 1, 1);
        assertEquals(Obstacle.Type.MOUNTAIN, o.getType());
    }

    @Test
    void getCornerAccessors() {
        Obstacle o = new Obstacle(1, 2, 3, 4, Obstacle.Type.LAKE);
        // Updated to match your actual getter names
        assertEquals(1, o.getTopLeftX());
        assertEquals(2, o.getTopLeftY());
        assertEquals(3, o.getBottomRightX());
        assertEquals(4, o.getBottomRightY());
    }

    @Test
    void typeEnumValues() {
        assertEquals(3, Obstacle.Type.values().length);
    }

    @Test
    void negativeCoordinatesWork() {
        Obstacle o = new Obstacle(-3, -3, -1, -1, Obstacle.Type.LAKE);
        assertTrue(o.blocksPosition(-2, -2));
        assertFalse(o.blocksPosition(0, 0));
    }

    @Test
    void justOutsideBoundary() {
        Obstacle o = new Obstacle(1, 1, 3, 3, Obstacle.Type.MOUNTAIN);
        assertFalse(o.blocksPosition(0, 1));
        assertFalse(o.blocksPosition(4, 3));
        assertFalse(o.blocksPosition(3, 4));
    }

    @Test
    void normalisesMixedCoordinates() {
        Obstacle o = new Obstacle(5, 1, 1, 3, Obstacle.Type.MOUNTAIN);
        assertEquals(1, o.getTopLeftX());
        assertEquals(5, o.getBottomRightX());
        assertEquals(1, o.getTopLeftY());
        assertEquals(3, o.getBottomRightY());
    }

    @Test
    void obstacleShouldBlockPositionInsideArea() {
        Obstacle obstacle = new Obstacle(1, 1, 3, 3, Obstacle.Type.MOUNTAIN);

        assertTrue(obstacle.blocksPosition(2, 2));
    }

    @Test
    void obstacleShouldNotBlockPositionOutsideArea() {
        Obstacle obstacle = new Obstacle(1, 1, 3, 3, Obstacle.Type.MOUNTAIN);

        assertFalse(obstacle.blocksPosition(5, 5));
    }
}
