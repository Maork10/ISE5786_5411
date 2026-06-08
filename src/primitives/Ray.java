package primitives;

import geometries.api.Intersectable;
import java.util.List;
import java.util.Objects;

/**
 * The Ray class represents a 3D ray in space, defined by a starting point (origin)
 * and a normalized direction vector.
 *
 * @author Maor
 */
public class Ray {

    /**
     * The starting point of the ray
     */
    private final Point _origin;

    /**
     * The normalized direction vector of the ray
     */
    private final Vector _direction;

    /**
     * Constructor for Ray.
     * Ensures that the direction vector is normalized before storing it.
     *
     * @param origin    the starting point of the ray
     * @param direction the direction vector (will be normalized automatically)
     */
    public Ray(Point origin, Vector direction) {
        _origin = origin;
        _direction = direction.normalize();
    }

    private static final double DELTA = 0.1;

    /**
     * Constructor for a ray shifted by DELTA along the normal to avoid self-intersections.
     *
     * @param head      the original starting point
     * @param direction the direction of the ray
     * @param normal    the normal at the starting point
     */
    public Ray(Point head, Vector direction, Vector normal) {
        // Move the head of the ray by DELTA in the direction of the normal or its opposite
        Vector epsVector = normal.scale(normal.dotProduct(direction) > 0 ? DELTA : -DELTA);
        this._origin = head.add(epsVector);
        this._direction = direction.normalize();
    }

    /**
     * Getter for the ray's origin point.
     *
     * @return the origin point
     */
    public Point origin() {
        return _origin;
    }

    /**
     * Getter for the ray's direction vector.
     *
     * @return the normalized direction vector
     */
    public Vector direction() {
        return _direction;
    }


    /**
     * Calculates a point on the ray at a given distance from the origin.
     * Uses exception catching to safely handle cases where scaling results in a zero vector.
     * * @param t the distance from the origin
     *
     * @return the calculated point
     */
    public Point getPoint(double t) {
        try {
            return _origin.add(_direction.scale(t));
        } catch (IllegalArgumentException e) {
            // If scaling creates a zero vector (because t is 0 or too small),
            // adding a zero vector just results in the original point.
            return _origin;
        }
    }

    /**
     * Finds the closest point to the start of the ray among a list of points.
     * Backward compatibility method that delegates to findClosestIntersection (DRY).
     *
     * @param points a list of points to search through
     * @return the closest point to the ray's origin, or null if the list is empty/null
     */
    public Point findClosestPoint(List<Point> points) {
        return points == null ? null
                : findClosestIntersection(
                points.stream()
                        .map(point -> new Intersectable.Intersection(null, point))
                        .toList()
        ).point;
    }


    /**
     * Finds the closest intersection to the start of the ray among a list of intersections.
     *
     * @param intersections a list of intersections to search through
     * @return the closest Intersection to the ray's origin, or null if the list is empty/null
     */
    public Intersectable.Intersection findClosestIntersection(List<Intersectable.Intersection> intersections) {
        if (intersections == null || intersections.isEmpty()) {
            return null;
        }

        Intersectable.Intersection closest = null;
        double minDistance = Double.POSITIVE_INFINITY;

        for (Intersectable.Intersection intersection : intersections) {
            double distance = _origin.distanceSquared(intersection.point);
            if (distance < minDistance) {
                minDistance = distance;
                closest = intersection;
            }
        }

        return closest;
    }


    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Ray other = (Ray) obj;
        return _origin.equals(other._origin) && _direction.equals(other._direction);
    }

    @Override
    public int hashCode() {
        return Objects.hash(_origin, _direction);
    }

    @Override
    public String toString() {
        return "Ray: " + _origin + "  " + _direction;
    }
}