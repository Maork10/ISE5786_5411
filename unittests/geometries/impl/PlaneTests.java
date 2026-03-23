package geometries.impl;

import org.junit.jupiter.api.Test;
import primitives.Point;
import primitives.Vector;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Unit tests for class {@link Plane}.
 * The tests verify the constructors and the calculation of the normal vector.
 */
class PlaneTests {

    /** Default constructor to satisfy JavaDoc generator */
    PlaneTests() {}

    /** Delta value for accuracy when comparing double values */
    private static final double DELTA = 1e-6;
    /** Error message for wrong normal calculation */
    private static final String ERROR_NORMAL = "ERROR: wrong normal calculation";
    /** Error message for exception not thrown */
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
}