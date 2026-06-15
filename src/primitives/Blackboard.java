package primitives;

import java.util.LinkedList;
import java.util.List;

/**
 * A utility class responsible for generating 2D sample points within a target area.
 * Supports both Grid and Jittered sampling patterns within Square or Circular bounding areas.
 * This fulfills the infrastructure requirement for all super-sampling features.
 */
public class Blackboard {
    private double size = 0d;           // Size of the target area (width or diameter)
    private int resolution = 1;         // N for an NxN grid (total points ~ N*N)
    private boolean isCircle = false;   // Default is a square target area
    private boolean useJitter = true;   // Default is Jittered (Bonus 3), false means regular Grid


    /**
     * Sets the size of the target area.
     *
     * @param size the width of the square or diameter of the circle
     * @return the Blackboard instance
     */
    public Blackboard setSize(double size) {
        this.size = size;
        return this;
    }

    /**
     * Sets the resolution of the grid. The total number of generated points will be up to resolution^2.
     *
     * @param resolution the number of rows/columns
     * @return the Blackboard instance
     */
    public Blackboard setResolution(int resolution) {
        this.resolution = resolution;
        return this;
    }

    /**
     * Sets whether the target area should be bounded by a circle.
     *
     * @param circle true for circular area, false for square
     * @return the Blackboard instance
     */
    public Blackboard setCircle(boolean circle) {
        this.isCircle = circle;
        return this;
    }

    /**
     * Sets whether to use Jittered sampling (adds a small random offset within each grid cell).
     *
     * @param useJitter true to enable Jittered sampling, false for strict Grid
     * @return the Blackboard instance
     */
    public Blackboard setUseJitter(boolean useJitter) {
        this.useJitter = useJitter;
        return this;
    }

    /**
     * Generates a list of 2D offset points based on the configured parameters.
     * For circular areas, points outside the circle radius are filtered out.
     *
     * @return a list of 2D points relative to the center (0,0)
     */
    public List<Point2D> generatePoints() {
        List<Point2D> points = new LinkedList<>();

        // Edge case: Feature is turned off (size 0) or only 1 ray requested
        if (resolution <= 1 || Util.isZero(size)) {
            points.add(new Point2D(0, 0)); // Return only the exact center
            return points;
        }

        double cellSize = size / resolution;
        double radius = size / 2;
        double radiusSq = radius * radius;

        for (int i = 0; i < resolution; i++) {
            for (int j = 0; j < resolution; j++) {

                // If Jitter is on, we pick a random spot inside the cell [0, 1).
                // If Jitter is off (Grid), we pick exactly the middle of the cell (0.5).
                double randomX = useJitter ? java.util.concurrent.ThreadLocalRandom.current().nextDouble() : 0.5;
                double randomY = useJitter ? java.util.concurrent.ThreadLocalRandom.current().nextDouble() : 0.5;

                // Calculate offset relative to the center (0,0)
                double xOffset = (j + randomX) * cellSize - radius;
                double yOffset = (i + randomY) * cellSize - radius;

                // Filter out points that fall outside the circle (if isCircle is true)
                if (isCircle) {
                    if (xOffset * xOffset + yOffset * yOffset > radiusSq) {
                        continue; // Skip and do not add to the list
                    }
                }

                points.add(new Point2D(xOffset, yOffset));
            }
        }
        return points;
    }
}