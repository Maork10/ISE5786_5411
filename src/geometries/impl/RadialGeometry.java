package geometries.impl;

import geometries.api.Geometry;

/**
 * Abstract class for geometric bodies with a radial property (radius).
 * Extends the base Geometry class.
 *
 * @author Maor
 */
public abstract class RadialGeometry extends Geometry {

    /**
     * The radius of the radial geometry
     */
    protected final double radius;

    /**
     * The squared radius of the radial geometry.
     * Saved for performance optimization to avoid repeated calculations.
     */
    protected final double _radiusSquared;

    /**
     * Constructor for RadialGeometry.
     * Initializes the radius and calculates the squared radius.
     *
     * @param radius the radius of the geometry
     */
    public RadialGeometry(double radius) {
        this.radius = radius;
        this._radiusSquared = radius * radius;
    }
}