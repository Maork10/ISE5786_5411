package geometries.api;

import primitives.Point;
import primitives.Vector;

/**
 * The Geometry abstract class serves as the base class for all geometric shapes.
 * It inherits the ability to find intersections from Intersectable.
 * * @author Maor
 */
public abstract class Geometry extends Intersectable {

    /**
     * Calculates the normal vector to the geometry at a given point.
     *
     * @param point the point on the geometry's surface
     * @return the normal vector at the given point
     */
    public abstract Vector getNormal(Point point);


}