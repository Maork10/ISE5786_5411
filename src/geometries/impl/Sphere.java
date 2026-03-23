package geometries.impl;

import primitives.Point;
import primitives.Vector;

/**
 * The Sphere class represents a 3D sphere in space.
 * It is defined by a center point and a radius (inherited from RadialGeometry).
 *
 * @author Maor
 */
public class Sphere extends RadialGeometry {

    /**
     * The center point of the sphere
     */
    private final Point _center;

    /**
     * Constructor for Sphere.
     * Initializes the center point and passes the radius to the superclass.
     *
     * @param center the center point of the sphere
     * @param radius the radius of the sphere
     */
    public Sphere(Point center, double radius) {
        super(radius);
        this._center = center;
    }

    /**
     * Calculates the normal vector to the sphere at a given point on its surface.
     * The normal is the normalized vector from the center to the given point.
     *
     * @param point a point on the surface of the sphere
     * @return the normalized normal vector
     */
    @Override
    public Vector getNormal(Point point) {
        return point.subtract(_center).normalize();
    }
}