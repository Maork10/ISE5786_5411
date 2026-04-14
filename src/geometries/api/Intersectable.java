package geometries.api;

import java.util.List;
import primitives.Point;
import primitives.Ray;

/**
 * Common abstract class for all geometries that are able
 * to calculate intersections with a ray.
 * * @author Maor
 */
public abstract class Intersectable {

    /**
     * Finds all intersection points between the geometry and a given ray.
     *
     * @param ray the ray intersecting the geometry
     * @return a list of intersection points, or null if there are no intersections
     */
    public abstract List<Point> findIntersections(Ray ray);
}