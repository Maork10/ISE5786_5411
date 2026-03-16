package geometries.impl;

import geometries.api.Geometry;
import primitives.Point;
import primitives.Vector;

/**
 * The Plane class represents a 2D plane in 3D space.
 * It is defined by a point on the plane and a normal vector to the plane.
 *
 * @author Maor
 */
public class Plane extends Geometry {

    /**
     * A point on the plane
     */
    private final Point _point;

    /**
     * The normal vector to the plane
     */
    private final Vector _normal;

    /**
     * Constructor that creates a plane from three points.
     * In this stage, it saves one point as a reference and sets the normal to null.
     *
     * @param p1 first point
     * @param p2 second point
     * @param p3 third point
     */
    public Plane(Point p1, Point p2, Point p3) {
        this._point = p1;
        this._normal = null;
        // Normal calculation from 3 points will be implemented in the next stage
    }

    /**
     * Constructor that creates a plane from a point and a normal vector.
     * The normal vector is normalized before being stored.
     *
     * @param point  a point on the plane
     * @param normal a normal vector to the plane
     */
    public Plane(Point point, Vector normal) {
        this._point = point;
        this._normal = normal.normalize();
    }

    @Override
    public Vector getNormal(Point point) {
        return _normal;
    }


}