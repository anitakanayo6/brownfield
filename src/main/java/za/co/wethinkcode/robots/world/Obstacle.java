package za.co.wethinkcode.robots.world;

public class Obstacle {
    public enum Type { MOUNTAIN, LAKE, PIT }
    private final int topLeftX;
    private final int topLeftY;
    private final int bottomRightX;
    private final int bottomRightY;
    private final Type type;

    public Obstacle(int xa, int ya, int xb, int yb, Type type) {
        this.topLeftX = Math.min(xa, xb);
        this.topLeftY = Math.min(ya, yb);
        this.bottomRightX = Math.max(xa, xb);
        this.bottomRightY = Math.max(ya, yb);
        this.type = type;
    }

    public Obstacle(int xa, int ya, int xb, int yb) {
        this.topLeftX = Math.min(xa, xb);
        this.topLeftY = Math.min(ya, yb);
        this.bottomRightX = Math.max(xa, xb);
        this.bottomRightY = Math.max(ya, yb);
        this.type = Type.MOUNTAIN;
    }

    public Obstacle(Position topLeft, Position bottomRight) {
        this.topLeftX = topLeft.getX();
        this.topLeftY = topLeft.getY();
        this.bottomRightX = bottomRight.getX();
        this.bottomRightY = bottomRight.getY();
        this.type = Type.MOUNTAIN;
    }

    public Obstacle(Position topLeft, Position bottomRight, Type type) {
        this.topLeftX = topLeft.getX();
        this.topLeftY = topLeft.getY();
        this.bottomRightX = bottomRight.getX();
        this.bottomRightY = bottomRight.getY();
        this.type = type;
    }

    /** Does this obstacle block sight (mountains do, lakes & pits don't). */
    public boolean blocksSight() {
        return type == Type.MOUNTAIN;
    }

    /** Is this obstacle deadly to step on (pit). */
    public boolean isDeadly() {
        return type == Type.PIT;
    }

    public boolean blocksPosition(int x, int y) {
        return x >= topLeftX &&
                x <= bottomRightX &&
                y >= topLeftY &&
                y <= bottomRightY;
    }

    public int getTopLeftX() {
        return topLeftX;
    }

    public int getTopLeftY() {
        return topLeftY;
    }

    public int getBottomRightX() {
        return bottomRightX;
    }

    public int getBottomRightY() {
        return bottomRightY;
    }

    public Type getType() { return type; }
}