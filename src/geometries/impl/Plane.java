package geometries.impl;

import geometries.api.Geometry;
import java.util.List;
import primitives.Point;
import primitives.Ray;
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


    @Override
    protected List<Intersection> calcIntersectionsHelper(Ray ray) {
        Point p0 = ray.origin();
        Vector v = ray.direction();

        // If the ray starts exactly at the plane's reference point,
        // trying to subtract them will throw a zero-vector exception.
        // Since t would be 0 anyway (and we only want t > 0), we return null.
        if (this._point.equals(p0)) {
            return null;
        }

        // The denominator: dot product of plane's normal and ray's direction
        double nv = this._normal.dotProduct(v);

        // BVA: If the denominator is 0, the ray is completely parallel to the plane [cite: 48-49].
        // It will either never hit it, or it is inside the plane. Either way, return null.
        if (primitives.Util.isZero(nv)) {
            return null;
        }

        // The numerator: dot product of plane's normal and the vector from P0 to Q
        Vector q0MinusP0 = this._point.subtract(p0);
        double nQMinusP0 = this._normal.dotProduct(q0MinusP0);

        // Calculate the distance 't' [cite: 50]
        double t = primitives.Util.alignZero(nQMinusP0 / nv);

        // EP & BVA: We only return the point if it is strictly in front of the camera (t > 0) [cite: 51-54]
        if (t <= 0) {
            return null;
        }

        // Return the calculated intersection point as an immutable list [cite: 52]
        return List.of(new Intersection(this, ray.getPoint(t)));
    }
}