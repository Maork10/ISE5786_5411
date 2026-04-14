package geometries.impl;

import java.util.List;
import org.junit.jupiter.api.Test;
import primitives.Point;
import primitives.Ray;
import primitives.Vector;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for class {@link Sphere}.
 * The tests verify the calculation of the normal vector and intersection points.
 */
class SphereTests {

    /**
     * Default constructor to satisfy JavaDoc generator
     */
    SphereTests() {
    }

    /**
     * Error message for wrong normal calculation
     */
    private static final String ERROR_NORMAL = "ERROR: wrong normal calculation";
    /**
     * Error message for sphere intersection failures
     */
    private static final String ERROR_SPHERE_INTERSECTION = "ERROR: Wrong sphere intersection result";

    /**
     * Sphere used in the intersection tests (Center: (1,0,0), Radius: 1)
     */
    private static final Sphere SPHERE = new Sphere(new Point(1, 0, 0), 1d);

    // Points and Vectors for tests
    private static final Point P01 = new Point(0, 0, 1);
    private static final Point P100 = new Point(1, 0, 0);
    private static final Point P_MINUS_1 = new Point(-1, 0, 0);

    private static final Vector V110 = new Vector(1, 1, 0);
    private static final Vector V310 = new Vector(3, 1, 0);
    private static final Vector V100 = new Vector(1, 0, 0);

    /**
     * Test method for {@link Sphere#getNormal(Point)}.
     */
    @Test
    void testGetNormal() {
        Sphere sphere = new Sphere(new Point(0, 0, 0), 1d);
        Point surfacePoint = new Point(0, 0, 1);
        Vector expectedNormal = new Vector(0, 0, 1);
        assertEquals(expectedNormal, sphere.getNormal(surfacePoint), ERROR_NORMAL);
    }

    /**
     * Test method for {@link Sphere#findIntersections(Ray)}.
     */
    @Test
    void testFindIntersections() {

        // ============ Equivalence Partitions Tests ==============

        // TC01: Ray's line is outside the sphere (0 points)
        assertNull(SPHERE.findIntersections(new Ray(P_MINUS_1, V110)), ERROR_SPHERE_INTERSECTION);

        // TC02: Ray starts before and crosses the sphere (2 points)
        Point p1 = new Point(0.0651530771650466, 0.355051025721682, 0);
        Point p2 = new Point(1.53484692283495, 0.844948974278318, 0);
        List<Point> result1 = SPHERE.findIntersections(new Ray(P_MINUS_1, V310));

        assertNotNull(result1, ERROR_SPHERE_INTERSECTION);
        assertEquals(2, result1.size(), ERROR_SPHERE_INTERSECTION);
        assertEquals(List.of(p1, p2), result1, ERROR_SPHERE_INTERSECTION); // Points must be sorted by distance

        // TC03: Ray starts inside the sphere (1 point)
        List<Point> result2 = SPHERE.findIntersections(new Ray(new Point(0.5, 0.5, 0), V310));
        assertNotNull(result2, ERROR_SPHERE_INTERSECTION);
        assertEquals(1, result2.size(), ERROR_SPHERE_INTERSECTION);
        assertEquals(List.of(p2), result2, ERROR_SPHERE_INTERSECTION);

        // TC04: Ray starts after the sphere (0 points)
        assertNull(SPHERE.findIntersections(new Ray(new Point(3, 1, 0), V310)), ERROR_SPHERE_INTERSECTION);

        // =============== Boundary Values Tests ==================

        // **** Group 1: Ray's line crosses the sphere (but not the center)
        // TC11: Ray starts at sphere and goes inside (1 point)
        List<Point> result11 = SPHERE.findIntersections(new Ray(p1, V310));
        assertNotNull(result11, ERROR_SPHERE_INTERSECTION);
        assertEquals(1, result11.size(), ERROR_SPHERE_INTERSECTION);
        assertEquals(List.of(p2), result11, ERROR_SPHERE_INTERSECTION);

        // TC12: Ray starts at sphere and goes outside (0 points)
        assertNull(SPHERE.findIntersections(new Ray(p2, V310)), ERROR_SPHERE_INTERSECTION);

        // **** Group 2: Ray's line goes through the center
        // TC21: Ray starts before the sphere (2 points)
        List<Point> result21 = SPHERE.findIntersections(new Ray(P_MINUS_1, V100));
        assertNotNull(result21, ERROR_SPHERE_INTERSECTION);
        assertEquals(2, result21.size(), ERROR_SPHERE_INTERSECTION);
        assertEquals(List.of(new Point(0, 0, 0), new Point(2, 0, 0)), result21, ERROR_SPHERE_INTERSECTION);

        // TC22: Ray starts at sphere and goes inside (1 point)
        List<Point> result22 = SPHERE.findIntersections(new Ray(new Point(0, 0, 0), V100));
        assertNotNull(result22, ERROR_SPHERE_INTERSECTION);
        assertEquals(1, result22.size(), ERROR_SPHERE_INTERSECTION);
        assertEquals(List.of(new Point(2, 0, 0)), result22, ERROR_SPHERE_INTERSECTION);

        // TC23: Ray starts inside (1 point)
        List<Point> result23 = SPHERE.findIntersections(new Ray(new Point(0.5, 0, 0), V100));
        assertNotNull(result23, ERROR_SPHERE_INTERSECTION);
        assertEquals(1, result23.size(), ERROR_SPHERE_INTERSECTION);
        assertEquals(List.of(new Point(2, 0, 0)), result23, ERROR_SPHERE_INTERSECTION);

        // TC24: Ray starts at the center (1 point)
        List<Point> result24 = SPHERE.findIntersections(new Ray(P100, V100));
        assertNotNull(result24, ERROR_SPHERE_INTERSECTION);
        assertEquals(1, result24.size(), ERROR_SPHERE_INTERSECTION);
        assertEquals(List.of(new Point(2, 0, 0)), result24, ERROR_SPHERE_INTERSECTION);

        // TC25: Ray starts at sphere and goes outside (0 points)
        assertNull(SPHERE.findIntersections(new Ray(new Point(2, 0, 0), V100)), ERROR_SPHERE_INTERSECTION);

        // TC26: Ray starts after sphere (0 points)
        assertNull(SPHERE.findIntersections(new Ray(new Point(3, 0, 0), V100)), ERROR_SPHERE_INTERSECTION);

        // **** Group 3: Ray's line is tangent to the sphere (all tests 0 points)
        // TC31: Ray starts before the tangent point
        assertNull(SPHERE.findIntersections(new Ray(new Point(0, 1, 0), V100)), ERROR_SPHERE_INTERSECTION);

        // TC32: Ray starts at the tangent point
        assertNull(SPHERE.findIntersections(new Ray(new Point(1, 1, 0), V100)), ERROR_SPHERE_INTERSECTION);

        // TC33: Ray starts after the tangent point
        assertNull(SPHERE.findIntersections(new Ray(new Point(2, 1, 0), V100)), ERROR_SPHERE_INTERSECTION);

        // **** Group 4: Special cases
        // TC41: Ray's line is outside, ray is orthogonal to ray start to sphere's center line
        assertNull(SPHERE.findIntersections(new Ray(new Point(-1, 0, 0), new Vector(0, 1, 0))), ERROR_SPHERE_INTERSECTION);

        // TC42: Ray starts inside, ray is orthogonal to ray start to sphere's center line
        List<Point> result42 = SPHERE.findIntersections(new Ray(new Point(0.5, 0, 0), new Vector(0, 1, 0)));
        assertNotNull(result42, ERROR_SPHERE_INTERSECTION);
        assertEquals(1, result42.size(), ERROR_SPHERE_INTERSECTION);
    }
}