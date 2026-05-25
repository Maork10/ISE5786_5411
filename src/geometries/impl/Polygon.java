package geometries.impl;

import geometries.api.Geometry;
import java.util.List;
import primitives.Point;
import primitives.Ray;
import primitives.Vector;
import static primitives.Util.isZero;

/**
 * Represents a convex polygon in a 3D Cartesian coordinate system.
 * <p>
 * The polygon is defined by an ordered sequence of vertices.
 * All vertices must lie in the same plane and be arranged along the
 * polygon edge path.
 * </p>
 * <p>
 * The polygon must be convex.
 * </p>
 *
 * @author Dan Zilberstein
 */
public class Polygon extends Geometry {
    /**
     * Ordered list of polygon vertices
     */
    protected final List<Point> _vertices;
    /**
     * Plane containing the polygon
     */
    protected final Plane _plane;
    /**
     * Number of vertices
     */
    private final int _size;

    /**
     * Constructs a convex polygon from ordered vertices.
     * <p>
     * The vertices must:
     * </p>
     * <ul>
     * <li>Contain at least three points</li>
     * <li>Be ordered along the polygon edge path</li>
     * <li>Lie in the same plane</li>
     * <li>Form a convex polygon</li>
     * </ul>
     *
     * @param vertices polygon vertices in edge order
     * @throws IllegalArgumentException if the vertices do not form a valid convex
     *                                  polygon
     */
    public Polygon(Point... vertices) {
        if (vertices.length < 3)
            throw new IllegalArgumentException("A polygon can't have less than 3 vertices");
        _vertices = List.of(vertices);
        _size = vertices.length;

        // Create the supporting plane using the first three vertices.
        // The plane stores the constant normal of the polygon.
        _plane = new Plane(vertices[0], vertices[1], vertices[2]);
        if (_size == 3) return; // no need for more tests for a Triangle

        Vector n = _plane.getNormal(vertices[0]);
        // Subtracting identical vertices would create a zero vector (illegal)
        Vector edge1 = vertices[_size - 1].subtract(vertices[_size - 2]);
        Vector edge2 = vertices[0].subtract(vertices[_size - 1]);

        // Cross product of consecutive edges determines orientation.
        // All edge pairs must produce the same sign relative to the normal,
        // otherwise the polygon is concave or vertices are unordered.
        boolean positive = edge1.crossProduct(edge2).dotProduct(n) > 0;
        for (var i = 1; i < _size; ++i) {
            // Test that the point is in the same plane as calculated originally
            if (!isZero(vertices[i].subtract(vertices[0]).dotProduct(n)))
                throw new IllegalArgumentException("All vertices of a polygon must lay in the same plane");
            // Test the consequent edges have
            edge1 = edge2;
            edge2 = vertices[i].subtract(vertices[i - 1]);
            if (positive != (edge1.crossProduct(edge2).dotProduct(n) > 0))
                throw new IllegalArgumentException("All vertices must be ordered and the polygon must be convex");
        }
    }

    @Override
    public Vector getNormal(Point point) {
        return _plane.getNormal(point);
    }


    @Override
    protected List<Intersection> calcIntersectionsHelper(Ray ray) {
        // Step 1: Intersect with the infinite plane the polygon rests on
        // As per instructions, flat geometries invoke findIntersections of the contained plane
        List<Point> planeIntersections = _plane.findIntersections(ray);

        // If the ray misses the plane entirely, or starts exactly on it, return null
        if (planeIntersections == null) {
            return null;
        }

        Point p0 = ray.origin();
        Vector v = ray.direction();

        int size = _vertices.size();
        boolean isPositive = false;
        boolean isNegative = false;

        // Step 2: The Inside/Outside Boundary Check
        for (int i = 0; i < size; i++) {
            // Get the current vertex and the next vertex to form an edge
            Point p1 = _vertices.get(i);
            Point p2 = _vertices.get((i + 1) % size);

            // Create vectors from the ray's origin to the two vertices of the edge
            Vector v1 = p1.subtract(p0);
            Vector v2 = p2.subtract(p0);

            // Calculate the normal of the triangular face formed by P0, p1, and p2
            Vector n = v1.crossProduct(v2).normalize();

            // Check the sign of the dot product between the ray's direction and the normal
            double vn = primitives.Util.alignZero(v.dotProduct(n));

            // BVA: If vn is exactly 0, the ray hit exactly on an edge or vertex.
            // We treat boundaries as a miss (return null)
            if (vn == 0) {
                return null;
            }

            // Record the sign
            if (vn > 0) {
                isPositive = true;
            } else {
                isNegative = true;
            }

            // EP: If we have seen both positive and negative signs, the ray is outside the polygon
            if (isPositive && isNegative) {
                return null;
            }
        }

        // EP: If we looped through all edges and all signs were the same, the point is strictly inside!
        // CRITICAL: Use 'this' (the Polygon), NOT the plane, to create the Intersection!
        Point point = planeIntersections.getFirst();
        return List.of(new Intersection(this, point));
    }
}
