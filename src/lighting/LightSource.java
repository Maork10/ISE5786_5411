package lighting;

import primitives.Color;
import primitives.Point;
import primitives.Vector;

/**
 * Interface representing an external light source in the scene.
 */
public interface LightSource {

    /**
     * Calculates the light intensity at a specific point in the scene.
     *
     * @param p the point to calculate the intensity for
     * @return the calculated light intensity as a Color
     */
    public Color getIntensity(Point p);

    /**
     * Calculates the normalized directional vector from the light source to a specific point.
     *
     * @param p the point to get the direction to
     * @return the normalized direction vector (l)
     */
    public Vector getL(Point p);

    /**
     * Calculates the distance from the light source to a given point.
     *
     * @param point the point to calculate the distance to
     * @return the distance
     */
    double getDistance(Point point);
}