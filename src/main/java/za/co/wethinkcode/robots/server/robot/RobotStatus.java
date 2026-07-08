package za.co.wethinkcode.robots.server.robot;

/**
 * Represents the operational status of a robot.
 * Using an enum prevents invalid states that a plain String would allow.
 */
public enum RobotStatus {
    NORMAL,  // waiting for the next command
    RELOAD,  // reloading weapon — cannot move
    REPAIR,  // repairing shields — cannot move
    DEAD     // robot has been destroyed and removed from the world
}