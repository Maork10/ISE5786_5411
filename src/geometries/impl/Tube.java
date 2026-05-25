package geometries.impl;

import java.util.List;
import primitives.Point;
import primitives.Ray;
import primitives.Util;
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
     * Handles the mathematical projection to find the exact center point on the axis.
     *
     * @param point a point on the surface of the tube
     * @return the normalized normal vector
     */
    @Override
    public Vector getNormal(Point point) {
        Point p0 = _axis.origin();
        Vector v = _axis.direction();

        // Calculate the vector from the tube's origin to the given point
        Vector p0ToPoint = point.subtract(p0);

        // Calculate the projection (t) of p0ToPoint onto the axis direction
        double t = v.dotProduct(p0ToPoint);

        // BVA: If t is zero, the point is exactly orthogonal to the ray's origin.
        // We can just use the origin itself as the center to avoid unnecessary calculations.
        if (Util.isZero(t)) {
            return p0ToPoint.normalize();
        }

        // EP: Find the center of the cross-section circle at the given point's height
        Point center = _axis.getPoint(t);

        // The normal is the vector from the exact center to the point, normalized
        return point.subtract(center).normalize();
    }


    @Override
    protected List<Intersection> calcIntersectionsHelper(Ray ray) {
        // Stage 3: To be implemented after writing tests
        return null;
    }
}