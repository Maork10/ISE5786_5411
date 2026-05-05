package primitives;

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
     * Finds the closest point to the head of the ray from a given list of points.
     *
     * @param points a list of intersection points
     * @return the closest point to the ray's origin, or null if the list is null/empty
     */
    public Point findClosestPoint(List<Point> points) {
        if (points == null || points.isEmpty()) {
            return null;
        }

        Point closestPoint = null;
        // Initialize with infinity as instructed to avoid double access to the first element
        double minDistance = Double.POSITIVE_INFINITY;

        for (Point point : points) {
            // Using distanceSquared instead of distance for performance optimization
            double distance = point.distanceSquared(this._origin);
            if (distance < minDistance) {
                minDistance = distance;
                closestPoint = point;
            }
        }

        return closestPoint;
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