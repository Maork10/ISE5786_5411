package geometries.impl;

import primitives.Point;
import primitives.Ray;
import primitives.Vector;

/**
 * The Cylinder class represents a finite 3D cylinder in space.
 * It extends the Tube class by adding a defined height.
 *
 * @author Maor
 */
public class Cylinder extends Tube {

    /**
     * The height of the cylinder
     */
    private final double _height;

    /**
     * Constructor for Cylinder.
     * Initializes the height, and passes the radius and central axis to the superclass (Tube).
     *
     * @param radius the radius of the cylinder
     * @param axis   the central axis ray of the cylinder
     * @param height the finite height of the cylinder
     */
    public Cylinder(double radius, Ray axis, double height) {
        super(radius, axis);
        this._height = height;
    }

    /**
     * Calculates the normal vector to the cylinder at a given point.
     * Checks if the point is on the bottom base, the top base, or the side.
     *
     * @param point a point on the surface of the cylinder
     * @return the normalized normal vector
     */
    @Override
    public Vector getNormal(Point point) {
        Point p0 = _axis.origin();
        Vector v = _axis.direction();

        // Check if the given point is exactly the origin (center of the bottom base)
        if (point.equals(p0)) {
            return v.scale(-1); // Normal points downwards
        }

        // Calculate the vector from the origin to the given point
        Vector p0ToPoint = point.subtract(p0);

        // Calculate the projection (t) of p0ToPoint onto the axis direction
        double t = primitives.Util.alignZero(v.dotProduct(p0ToPoint));

        // If t == 0, the point is on the bottom base
        if (t == 0) {
            return v.scale(-1);
        }

        // If t == height, the point is on the top base
        if (t == _height) {
            return v; // Normal points upwards
        }

        // Otherwise, the point is on the side, so we use the Tube's logic!
        return super.getNormal(point);
    }
}