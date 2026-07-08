package za.co.wethinkcode.robots.world;

import za.co.wethinkcode.robots.server.robot.Robot;

import java.util.ArrayList;
import java.util.Enumeration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

public class World {
    private final int width;
    private final int height;
    private final int visibility;
    private final List<Obstacle> obstacles;
    private final ConcurrentHashMap<String, Robot> robots = new ConcurrentHashMap<>();
    private final Random random = new Random();
    private final int maxShieldStrength;
    private final int reloadTime;
    private final int shieldRepairTime;

    public World(WorldConfig config) {
        this.width = config.getWidth();
        this.height = config.getHeight();
        this.visibility = config.getVisibility();
        this.obstacles = config.getObstacles();
        this.maxShieldStrength = config.getMaxShieldStrength();
        this.reloadTime = config.getReloadTime();
        this.shieldRepairTime = config.getShieldRepairTime();
    }

    public synchronized boolean isInBounds(int x, int y) {
        int xb = width / 2;
        int yb = height / 2;
        return x >= -xb && x <= xb && y >= -yb && y <= yb;
    }

    public synchronized boolean isPositionAllowed(int x, int y) {
        if (!isInBounds(x, y)) return false;
        for (Obstacle obstacle : obstacles) {
            if (obstacle.blocksPosition(x, y)) return false;
        }
        for (Robot r : robots.values()) {
            if (r.getX() == x && r.getY() == y) return false;
        }
        return true;
    }

    public synchronized boolean nameTaken(String name) {
        return robots.keySet().stream().anyMatch(k -> k.equalsIgnoreCase(name));
    }

    public synchronized Robot getRobot(String name) {
        return robots.entrySet().stream()
                .filter(e -> e.getKey().equalsIgnoreCase(name))
                .map(Map.Entry::getValue)
                .findFirst()
                .orElse(null);
    }

    public synchronized Position getRandomPosition() {
        int xBoundary = width / 2;
        int yBoundary = height / 2;
        for (int i = 0; i < 1000; i++) {
            int x = random.nextInt(width + 1) - xBoundary;
            int y = random.nextInt(height + 1) - yBoundary;
            if (isPositionAllowed(x, y)) return new Position(x, y);
        }
        return null;
    }

    public synchronized boolean addRobot(String robotName, Robot robot) {
        if (robots.containsKey(robotName)) return false;

        Position position = getRandomPosition();
        if (position == null) return false;

        robot.setPosition(position.getX(),position.getY());
        robots.put(robotName, robot);
        return true;
    }

    public synchronized void removeRobot(String robotName) {
        robots.remove(robotName);
    }

    public synchronized boolean tryMove(Robot robot, Direction direction, int steps) {
        int[] delta = directionDelta(direction);
        int dx = delta[0];
        int dy = delta[1];
        int x = robot.getX();
        int y = robot.getY();
        boolean fullyMoved = true;

        for (int i = 0; i < steps; i++) {
            int nx = x + dx;
            int ny = y + dy;

            for (Obstacle o : obstacles) {
                if (o.isDeadly() && o.blocksPosition(nx, ny)) {
                    robot.setPosition(nx, ny);
                    robot.die();
                    robots.values().remove(robot);
                    return false;
                }
            }

            if (!isPositionAllowed(nx, ny)) {
                fullyMoved = false;
                break;
            }
            x = nx;
            y = ny;
        }

        robot.setPosition(x, y);
        return fullyMoved;
    }

    public synchronized List<Map<String, Object>> look(Robot self) {
        List<Map<String, Object>> objects = new ArrayList<>();
        for (Direction dir : Direction.values()) {
            scan(self, dir, objects);
        }
        return objects;
    }

    /**
     * Scans in one direction from the robot's position all the way to the
     * world edge — no visibility cap. Reports the FIRST thing found in each
     * direction (edge, obstacle, or other robot) plus its distance.
     */
    private void scan(Robot self, Direction dir, List<Map<String, Object>> out) {
        int[] delta = directionDelta(dir);
        int dx = delta[0];
        int dy = delta[1];
        int x  = self.getX();
        int y  = self.getY();

        for (int step = 1; step <= visibility; step++) {
            int cx = x + dx * step;
            int cy = y + dy * step;

            // Hit the world boundary — always report edge
            if (!isInBounds(cx, cy)) {
                out.add(seenObject(dir, "EDGE", step));
                return;
            }

            // Check for another robot at this exact cell
            for (Robot r : robots.values()) {
                if (r != self && r.getX() == cx && r.getY() == cy) {
                    out.add(seenObject(dir, "ROBOT", step));
                    return;
                }
            }

            // Check for an obstacle at this exact cell
            for (Obstacle o : obstacles) {
                if (o.blocksPosition(cx, cy)) {
                    if (o.blocksSight()) {
                        // Mountain — blocks further sight
                        out.add(seenObject(dir, "OBSTACLE", step));
                        return;
                    }
                    // Lake / pit — visible but doesn't block sight
                    out.add(seenObject(dir, o.getType().name(), step));
                    return;
                }
            }
        }

        // Check if the edge is just one step beyond visibility range
        int ex = x + dx * (visibility + 1);
        int ey = y + dy * (visibility + 1);
        if (!isInBounds(ex, ey)) {
            out.add(seenObject(dir, "EDGE", visibility + 1));
        }
    }

    private static Map<String, Object> seenObject(Direction dir, String type, int dist) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("direction", dir);
        m.put("type", type);
        m.put("distance", dist);
        return m;
    }

    public synchronized Robot fireFrom(Robot shooter, int range) {
        int[] delta = directionDelta(shooter.getDirection());
        int dx = delta[0];
        int dy = delta[1];

        for (int step = 1; step <= range; step++) {
            int cx = shooter.getX() + dx * step;
            int cy = shooter.getY() + dy * step;
            if (!isInBounds(cx, cy)) return null;
            for (Obstacle o : obstacles) {
                if (o.blocksSight() && o.blocksPosition(cx, cy)) return null;
            }
            for (Robot r : robots.values()) {
                if (r != shooter && r.getX() == cx && r.getY() == cy) return r;
            }
        }
        return null;
    }

    public Enumeration<String> getRobots() {
        return robots.keys();
    }

    public List<Obstacle> getObstacles() {
        return obstacles;
    }

    public int getVisibility() {
        return visibility;
    }

    public int getMaxShieldStrength() {
        return maxShieldStrength;
    }

    public int getShieldRepairTime() {
        return shieldRepairTime;
    }

    public int getReloadTime() {
        return reloadTime;
    }

    public synchronized String dumpString() {
        StringBuilder sb = new StringBuilder();
        sb.append("World ").append(width).append("x").append(height)
                .append(" visibility=").append(visibility).append("\n");
        sb.append("Obstacles:\n");
        for (Obstacle o : obstacles) {
            sb.append("  ").append(o.getType())
                    .append(" [").append(o.getTopLeftX()).append(",").append(o.getTopLeftY()).append("] -> [")
                    .append(o.getBottomRightX()).append(",").append(o.getBottomRightY()).append("]\n");
        }
        sb.append("Robots:\n");
        for (Robot r : robots.values()) {
            sb.append("  ").append(r).append("\n");
        }
        return sb.toString();
    }

    public void dump() {
        System.out.print(dumpString());
    }

    private static int[] directionDelta(Direction direction) {
        return switch (direction) {
            case NORTH -> new int[]{0, 1};
            case SOUTH -> new int[]{0, -1};
            case EAST  -> new int[]{1, 0};
            case WEST  -> new int[]{-1, 0};
        };
    }
}