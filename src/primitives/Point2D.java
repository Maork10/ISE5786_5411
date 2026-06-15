package primitives;

/**
 * Represents a 2D point or offset on a target area (Blackboard).
 * Used primarily for generating super-sampling points before mapping them to 3D space.
 */
public class Point2D {
    public final double x;
    public final double y;

    /**
     * Constructs a 2D point.
     *
     * @param x the x coordinate (offset)
     * @param y the y coordinate (offset)
     */
    public Point2D(double x, double y) {
        this.x = x;
        this.y = y;
    }
}