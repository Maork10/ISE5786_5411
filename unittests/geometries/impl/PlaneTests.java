package geometries.impl;

import java.util.List;
import org.junit.jupiter.api.Test;
import primitives.Point;
import primitives.Ray;
import primitives.Vector;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for class {@link Plane}.
 * The tests verify the constructors and the calculation of the normal vector.
 */
class PlaneTests {

    /**
     * Default constructor to satisfy JavaDoc generator
     */
    PlaneTests() {
    }

    /**
     * Delta value for accuracy when comparing double values
     */
    private static final double DELTA = 1e-6;
    /**
     * Error message for wrong normal calculation
     */
    private static final String ERROR_NORMAL = "ERROR: wrong normal calculation";
    /**
     * Error message for exception not thrown
     */
    private static final String ERROR_NO_EXCEPTION = "ERROR: expected exception was not thrown";

    // ================== Tests ==================

    /**
     * Test method for {@link Plane#Plane(Point, Point, Point)}.
     */
    @Test
    void testConstructorPoints() {
        Point p1 = new Point(1, 0, 0);
        Point p2 = new Point(0, 1, 0);
        Point p3 = new Point(0, 0, 1);

        // ============ Equivalence Partitions Tests ==============
        // TC01: Correct construction with 3 non-collinear points
        assertDoesNotThrow(() -> new Plane(p1, p2, p3), "Failed constructing a correct plane");

        // =============== Boundary Values Tests ==================
        // TC11: Two coinciding points
        assertThrows(IllegalArgumentException.class, () -> new Plane(p1, p1, p3), ERROR_NO_EXCEPTION);

        // TC12: Three coinciding points
        assertThrows(IllegalArgumentException.class, () -> new Plane(p1, p1, p1), ERROR_NO_EXCEPTION);

        // TC13: Three points on the same line
        Point p4 = new Point(2, 0, 0);
        Point p5 = new Point(3, 0, 0);
        assertThrows(IllegalArgumentException.class, () -> new Plane(p1, p4, p5), ERROR_NO_EXCEPTION);
    }

    /**
     * Test method for {@link Plane#Plane(Point, Vector)}.
     */
    @Test
    void testConstructorPointVector() {
        // ============ Equivalence Partitions Tests ==============
        // TC01: Ensure the normal vector is normalized in the constructor
        Point p = new Point(1, 2, 3);
        Vector v = new Vector(0, 3, 4); // Length is 5
        Plane plane = new Plane(p, v);

        // The normal should be normalized (length = 1)
        assertEquals(1d, plane.getNormal(p).length(), DELTA, "Constructor does not normalize the vector");
    }

    /**
     * Test method for {@link Plane#getNormal(Point)}.
     */
    @Test
    void testGetNormal() {
        Point p1 = new Point(1, 0, 0);
        Point p2 = new Point(0, 1, 0);
        Point p3 = new Point(0, 0, 1);
        Plane plane = new Plane(p1, p2, p3);

        // ============ Equivalence Partitions Tests ==============
        // TC01: Normal at a general point on the plane (not the reference point)
        Point pointOnPlane = new Point(0.5, 0.5, 0);
        Vector normal = plane.getNormal(pointOnPlane);
        assertEquals(1d, normal.length(), DELTA, ERROR_NORMAL);

        // =============== Boundary Values Tests ==================
        // TC11: Normal at the reference point of the plane
        Vector normalAtRef = plane.getNormal(p1);
        assertEquals(1d, normalAtRef.length(), DELTA, ERROR_NORMAL);

        // Ensure both normals are the same (a plane has the same normal everywhere)
        assertEquals(normal, normalAtRef, "Normal at reference point is different from general point");
    }


    /**
     * Error message for plane intersection failures
     */
    private static final String ERROR_PLANE_INTERSECTION = "ERROR: Wrong plane intersection result";

    /**
     * A simple plane for testing. It lies perfectly flat on the X-Y grid (Z = 0)
     */
    private static final Plane PLANE = new Plane(new Point(0, 0, 0), new Vector(0, 0, 1));

    /**
     * Test method for {@link Plane#findIntersections(Ray)}.
     */
    @Test
    void testFindIntersections() {
        // ============ Equivalence Partitions Tests ==============

        // TC01: Ray intersects the plane at an acute angle (1 point)
        // The ray starts below the plane (Z = -1) and shoots diagonally upward.
        List<Point> result01 = PLANE.findIntersections(new Ray(new Point(1, 1, -1), new Vector(-1, -1, 1)));
        assertNotNull(result01, ERROR_PLANE_INTERSECTION);
        assertEquals(1, result01.size(), ERROR_PLANE_INTERSECTION);
        assertEquals(List.of(new Point(0, 0, 0)), result01, ERROR_PLANE_INTERSECTION);

        // TC02: Ray does not intersect the plane (0 points)
        // The ray starts above the plane (Z = 1) and shoots diagonally upward, away from the plane.
        assertNull(PLANE.findIntersections(new Ray(new Point(1, 1, 1), new Vector(1, 1, 1))), ERROR_PLANE_INTERSECTION);

        // =============== Boundary Values Tests ==================

        // **** Group 1: Ray is parallel to the plane
        // TC11: The ray is parallel and included in the plane (starts exactly on Z = 0)
        assertNull(PLANE.findIntersections(new Ray(new Point(1, 1, 0), new Vector(1, 0, 0))), ERROR_PLANE_INTERSECTION);

        // TC12: The ray is parallel but not included in the plane (starts on Z = 1)
        assertNull(PLANE.findIntersections(new Ray(new Point(1, 1, 1), new Vector(1, 0, 0))), ERROR_PLANE_INTERSECTION);

        // **** Group 2: Ray is orthogonal (90 degrees) to the plane
        // TC13: Ray starts before the plane and shoots straight at it
        List<Point> result13 = PLANE.findIntersections(new Ray(new Point(1, 1, -1), new Vector(0, 0, 1)));
        assertNotNull(result13, ERROR_PLANE_INTERSECTION);
        assertEquals(1, result13.size(), ERROR_PLANE_INTERSECTION);
        assertEquals(List.of(new Point(1, 1, 0)), result13, ERROR_PLANE_INTERSECTION);

        // TC14: Ray starts exactly ON the plane and shoots straight up
        assertNull(PLANE.findIntersections(new Ray(new Point(1, 1, 0), new Vector(0, 0, 1))), ERROR_PLANE_INTERSECTION);

        // TC15: Ray starts after the plane and shoots straight up (away from it)
        assertNull(PLANE.findIntersections(new Ray(new Point(1, 1, 1), new Vector(0, 0, 1))), ERROR_PLANE_INTERSECTION);

        // **** Group 3: Ray is neither orthogonal nor parallel, but starts ON the plane
        // TC16: Ray starts on the plane, but not at the plane's reference point (Q)
        assertNull(PLANE.findIntersections(new Ray(new Point(1, 1, 0), new Vector(1, 1, 1))), ERROR_PLANE_INTERSECTION);

        // TC17: Ray starts exactly at the plane's reference point (Q = (0,0,0))
        assertNull(PLANE.findIntersections(new Ray(new Point(0, 0, 0), new Vector(1, 1, 1))), ERROR_PLANE_INTERSECTION);
    }
}