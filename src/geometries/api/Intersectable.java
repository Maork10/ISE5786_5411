package geometries.api;

import java.util.List;
import lighting.LightSource;
import primitives.Material;
import primitives.Point;
import primitives.Ray;
import primitives.Vector;

/**
 * Common interface/abstract class for all geometries that intersect with a Ray.
 * * @author Maor
 */
public abstract class Intersectable {

    /**
     * A Passive Data Structure (PDS) class representing an intersection point
     * and the specific geometry it intersected with.
     */
    public static class Intersection {

        /**
         * The geometry intersected by the ray
         */
        public final Geometry geometry;
        /**
         * The intersection point on the geometry
         */
        public final Point point;

        /**
         * The material of the intersected geometry
         */
        public final Material material; //


        // --- Cache fields for Phong reflection model ---

        /**
         * The normal vector at the intersection point
         */
        public Vector normal;
        /**
         * The direction vector of the intersecting ray (from the camera)
         */
        public Vector v;
        /**
         * The dot product of v and normal
         */
        public double vn;

        /**
         * The current light source being processed
         */
        public LightSource light;
        /**
         * The direction vector from the light source to the intersection point
         */
        public Vector l;
        /**
         * The dot product of l and normal
         */
        public double ln;

        public Intersection(Geometry geometry, Point point) {
            this.geometry = geometry;
            this.point = point;
            this.material = geometry == null ? new Material() : geometry.getMaterial();
        }

        @Override
        public boolean equals(Object obj) {
            if (this == obj) return true;
            if (obj == null || getClass() != obj.getClass()) return false;
            Intersection other = (Intersection) obj;
            // Geometry compared by reference (==), point compared by value (.equals)
            return this.geometry == other.geometry && this.point.equals(other.point);
        }

        @Override
        public String toString() {
            return "Intersection{" +
                    "geometry=" + geometry +
                    ", point=" + point +
                    '}';
        }
    }

    // =======================================================================
    // NVI Pattern (Non-Virtual Interface) Implementation
    // =======================================================================

    /**
     * Finds intersections of a ray with the geometry.
     * Backward compatibility method for earlier stage  s.
     * Uses DRY principle by delegating the calculation to the new NVI method.
     *
     * @param ray the intersecting ray
     * @return a list of intersection points, or null if no intersections are found
     */
    public final List<Point> findIntersections(Ray ray) {
        List<Intersection> intersections = calcIntersections(ray);
        return intersections == null ? null
                : intersections.stream()
                .map(intersection -> intersection.point)
                .toList();
    }

    /**
     * Calculates intersections of a ray with the geometry, including the geometry itself.
     * NVI (Non-Virtual Interface) public non-virtual method.
     *
     * @param ray the intersecting ray
     * @return a list of Intersection objects, or null if no intersections are found
     */
    public final List<Intersection> calcIntersections(Ray ray) {
        return calcIntersectionsHelper(ray);
    }

    /**
     * Helper method for calculating intersections.
     * To be implemented by each specific geometry class.
     *
     * @param ray the intersecting ray
     * @return a list of Intersection objects, or null if no intersections are found
     */
    protected abstract List<Intersection> calcIntersectionsHelper(Ray ray);


}