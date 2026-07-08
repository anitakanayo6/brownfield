package za.co.wethinkcode.robots.client;

import java.util.List;
import java.util.Map;

/**
 * Client-side shadow of the real server robot.
 * Stores last known state from server responses — no game logic here.
 */

public class Robot {
    private final String name;
    private final String make;

    // Last known state — updated after every server response
    private int x, y;
    private String direction;
    private String status;
    private int shields;
    private int shots;

    public Robot(String name, String make) {
        this.name = name;
        this.make = make;
    }

    public String getName() {return name;}
    public String getMake() {return make;}
    public int getX()            { return x; }
    public int getY()            { return y; }
    public String getDirection() { return direction; }
    public String getStatus()    { return status; }
    public int getShields()      { return shields; }
    public int getShots()        { return shots; }

    /** Returns true if the last known status was DEAD. */
    public boolean isDead() { return "DEAD".equals(status); }

    /** Updates local state from a server response state map. */
    public void updateState(Map<String, Object> state) {
        List<Integer> pos = (List<Integer>) state.get("position");
        this.x         = pos.get(0);
        this.y         = pos.get(1);
        this.direction = (String) state.get("direction");
        this.status    = (String) state.get("status");
        this.shields   = ((Number) state.get("shields")).intValue();
        this.shots     = ((Number) state.get("shots")).intValue();
    }

    /** Returns a summary of the robot's last known state for display. */
    @Override
    public String toString() {
        return "Robot: " + name +
                "\nStatus: " + status +
                "\nPosition: (" + x + ", " + y + ")" +
                "\nFacing: " + direction +
                "\nShields: " + shields + ", Shots: " + shots;
    }

}
