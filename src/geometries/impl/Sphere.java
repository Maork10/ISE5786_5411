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

    @Override
    public Vector getNormal(Point point) {
        // According to the instructions for Stage 1, this returns null
        return null;
    }
}