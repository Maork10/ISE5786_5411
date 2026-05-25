package geometries.impl;

import java.util.List;
import primitives.Point;
import primitives.Ray;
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


    @Override
    protected List<Intersection> calcIntersectionsHelper(Ray ray) {
        Point p0 = ray.origin();
        Vector v = ray.direction();

        Point o = _center; // The sphere's center point
        double r = _radius; // The sphere's radius (inherited from RadialGeometry)

        // BVA: If the ray starts exactly at the center of the sphere
        if (o.equals(p0)) {
            return List.of(new Intersection(this, ray.getPoint(r)));
        }

        // Vector from ray origin to sphere center
        Vector u = o.subtract(p0);

        // Projection of u onto the ray's direction
        double tm = primitives.Util.alignZero(v.dotProduct(u));

        // Shortest distance from the sphere's center to the ray
        double d = primitives.Util.alignZero(Math.sqrt(u.lengthSquared() - tm * tm));

        // If the distance is greater or equal to the radius, there are no valid intersections
        if (d >= r) {
            return null;
        }

        // Distance from the projection point to the shell of the sphere
        double th = primitives.Util.alignZero(Math.sqrt(r * r - d * d));

        // Calculate the two intersection distances
        double t1 = primitives.Util.alignZero(tm - th);
        double t2 = primitives.Util.alignZero(tm + th);

        // EP & BVA: We only return points that are strictly in front of the camera (t > 0)
        if (t1 > 0 && t2 > 0) {
            // t1 is always smaller than t2, so returning them in this order guarantees they are sorted by distance
            return List.of(new Intersection(this, ray.getPoint(t1)), new Intersection(this, ray.getPoint(t2)));
        }
        if (t1 > 0) {
            return List.of(new Intersection(this, ray.getPoint(t1)));
        }
        if (t2 > 0) {
            return List.of(new Intersection(this, ray.getPoint(t2)));
        }

        // If both t1 and t2 are <= 0, the sphere is completely behind the camera
        return null;
    }

}