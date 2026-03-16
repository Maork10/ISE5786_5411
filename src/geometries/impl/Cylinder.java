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

    @Override
    public Vector getNormal(Point point) {
        // According to the instructions for Stage 1, this returns null
        return null;
    }
}