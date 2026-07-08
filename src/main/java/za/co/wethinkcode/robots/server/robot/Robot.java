package za.co.wethinkcode.robots.server.robot;

import za.co.wethinkcode.robots.world.Direction;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Represents a robot in the world — the server-side source of truth.
 * Manages all robot state and game logic including movement,
 * combat and status transitions.
 *
 * The client-side Robot is just a shadow of this class.
 */

public class Robot {

    private final String name;
    private final String make;
    private int x, y;
    private Direction direction;
    private RobotStatus status;
    private int maxShields, shields;
    private int maxShots, shots;

    /** Creates a default shooter robot with 5 shields and 5 shots. */
    public Robot(String name) {
        this(name, "shooter", 5, 5);
    }

    /**
     * Creates a robot with custom configuration.
     * Always starts at (0,0) facing NORTH — world assigns real position on launch.
     */
    public Robot(String name, String make, int maxShields, int maxShots) {
        this.name = name;
        this.make = make;
        this.maxShields = maxShields;
        this.shields = maxShields;
        this.maxShots = maxShots;
        this.shots = maxShots;
        this.x = 0;
        this.y = 0;
        this.direction = Direction.NORTH;
        this.status = RobotStatus.NORMAL;
    }

    // --- Getters ---
    public String getName()         { return name; }
    public String getMake()         { return make; }
    public int getX()               { return x; }
    public int getY()               { return y; }
    public Direction getDirection() { return direction; }
    public RobotStatus getStatus()  { return status; }
    public int getShields()         { return shields; }
    public int getMaxShields()      { return maxShields; }
    public int getShots()           { return shots; }
    public int getMaxShots()        { return maxShots; }

    // --- Status checks ---
    public boolean isDead()   { return this.status == RobotStatus.DEAD; }
    public boolean isNormal() { return this.status == RobotStatus.NORMAL; }

    // --- Status transitions ---
    /** Kills the robot — called when it falls into a pit. */
    public void die()         { this.status = RobotStatus.DEAD; }
    public void startReload() { this.status = RobotStatus.RELOAD; }
    public void startRepair() { this.status = RobotStatus.REPAIR; }

    // --- Position and direction ---
    /** Called by World to place the robot after launch or movement. */
    public void setPosition(int x, int y) { this.x = x; this.y = y; }
    public void setDirection(Direction d) { this.direction = d; }
    public void turnLeft()  { this.direction = direction.left(); }
    public void turnRight() { this.direction = direction.right(); }

    // --- Combat ---
    /** Higher shot capacity = longer range. */
    public int getRange() {
        return switch (maxShots) {
            case 1 -> 1;
            case 2 -> 2;
            case 3 -> 3;
            case 4 -> 4;
            case 5 -> 5;
            default -> 1;
        };
    }

    /** Reduces shields by one. Returns true if the robot died. */
    public boolean takeHit() {
        if (isDead()) return true;
        shields--;
        if (shields <= 0) {
            shields = 0;
            status = RobotStatus.DEAD;
            return true;
        }
        return false;
    }

    /** Fires one shot. Returns false if dead or out of ammo. */
    public boolean fireShot() {
        if (isDead() || shots <= 0) return false;
        shots--;
        return true;
    }

    // --- Recovery ---
    public void reloadFull() { this.shots = maxShots; this.status = RobotStatus.NORMAL; }
    public void repairFull() { this.shields = maxShields; this.status = RobotStatus.NORMAL; }

    /** Builds the state map included in every protocol response. */
    public Map<String, Object> stateMap() {
        Map<String, Object> s = new LinkedHashMap<>();
        s.put("position", new int[]{ x, y });
        s.put("direction", direction.name());
        s.put("shields", shields);
        s.put("shots", shots);
        s.put("status", status.name());
        return s;
    }

    // For debugging only — stateMap() handles protocol responses
    @Override
    public String toString() {
        return "Robot: " + name +
                "\nStatus: " + status +
                "\nPosition: (" + x + ", " + y + ")" +
                "\nFacing: " + direction +
                "\nShields: " + shields + ", Shots: " + shots;
    }
}
