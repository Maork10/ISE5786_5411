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
     * Calculates the normal vector by computing the cross product of two vectors on the plane.
     *
     * @param p1 first point
     * @param p2 second point
     * @param p3 third point
     * @throws IllegalArgumentException if the points are collinear or coinciding
     */
    public Plane(Point p1, Point p2, Point p3) {
        this._point = p1;


        Vector v1 = p2.subtract(p1);
        Vector v2 = p3.subtract(p1);


        this._normal = v1.crossProduct(v2).normalize();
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