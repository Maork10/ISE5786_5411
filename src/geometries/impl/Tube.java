package geometries.impl;

import primitives.Point;
import primitives.Ray;
import primitives.Vector;

/**
 * The Tube class represents an infinite 3D tube (cylinder) in space.
 * It is defined by a central axis (Ray) and a radius (inherited from RadialGeometry).
 *
 * @author Maor
 */
public class Tube extends RadialGeometry {

    /**
     * The central axis of the tube
     */
    protected final Ray _axis;

    /**
     * Constructor for Tube.
     * Initializes the central axis and passes the radius to the superclass.
     *
     * @param radius the radius of the tube
     * @param axis   the central axis ray of the tube
     */

    public Tube(double radius, Ray axis) {
        super(radius);
        this._axis = axis;
    }

    /**
     * Calculates the normal vector to the tube at a given point on its surface.
     *
     * @param point a point on the surface of the tube
     * @return the normalized normal vector
     */
    @Override
    public Vector getNormal(Point point) {
        Point p0 = _axis.origin();
        Vector v = _axis.direction();

        // Calculate the vector from the origin to the given point
        Vector p0ToPoint = point.subtract(p0);

        // Calculate the projection (t) of p0ToPoint onto the axis direction
        double t = v.dotProduct(p0ToPoint);

        // Find the center of the cross-section circle at the given point's height
        // We use the getPoint(t) method we implemented in Ray!
        Point center = _axis.getPoint(t);

        // The normal is the vector from the center to the point, normalized
        return point.subtract(center).normalize();
    }
}