package geometries.impl;

import org.junit.jupiter.api.Test;
import primitives.Point;
import primitives.Vector;
import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Unit tests for class {@link Triangle}.
 * The tests verify the calculation of the normal vector.
 */
class TriangleTests {

    /** Default constructor to satisfy JavaDoc generator */
    TriangleTests() {}

    /** Delta value for accuracy when comparing double values */
    private static final double DELTA = 1e-6;
    /** Error message for wrong normal calculation */
    private static final String ERROR_NORMAL = "ERROR: wrong normal calculation";

    /**
     * Test method for {@link Triangle#getNormal(Point)}.
     */
    @Test
    void testGetNormal() {
        // Create a simple triangle on the XY plane
        Point p1 = new Point(0, 0, 0);
        Point p2 = new Point(1, 0, 0);
        Point p3 = new Point(0, 1, 0);
        Triangle triangle = new Triangle(p1, p2, p3);

        // ============ Equivalence Partitions Tests ==============
        // TC01: Normal at a general point on the triangle
        Vector normal = triangle.getNormal(new Point(0.2, 0.2, 0));

        // Ensure the normal is a unit vector
        assertEquals(1d, normal.length(), DELTA, "Triangle normal is not a unit vector");

        // Ensure the normal is orthogonal to the triangle's edges
        Vector edge1 = p2.subtract(p1);
        Vector edge2 = p3.subtract(p1);

        assertEquals(0d, normal.dotProduct(edge1), DELTA, "Normal is not orthogonal to edge 1");
        assertEquals(0d, normal.dotProduct(edge2), DELTA, "Normal is not orthogonal to edge 2");
    }
}