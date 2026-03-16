package geometries.api;

import primitives.Point;
import primitives.Vector;

/**
 * Interface for all geometric objects in the 3D space.
 * All geometric shapes must implement a method to find the normal vector at a given point.
 *
 * @author Maor
 */
public abstract class Geometry {

    /**
     * Calculates the normal vector to the geometric body at a specific point.
     *
     * @param point the point on the surface of the body
     * @return the normal vector (unit vector perpendicular to the surface)
     */
    public abstract Vector getNormal(Point point);
}