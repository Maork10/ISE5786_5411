package geometries.impl;

import org.junit.jupiter.api.Test;
import primitives.Point;
import primitives.Vector;
import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Unit tests for class {@link Sphere}.
 * The tests verify the calculation of the normal vector.
 */
class SphereTests {

    /** Default constructor to satisfy JavaDoc generator */
    SphereTests() {}

    /** Error message for wrong normal calculation */
    private static final String ERROR_NORMAL = "ERROR: wrong normal calculation";

    /**
     * Test method for {@link Sphere#getNormal(Point)}.
     */
    @Test
    void testGetNormal() {
        // Create a sphere with radius 1 centered at the origin
        Sphere sphere = new Sphere(new Point(0, 0, 0), 1d);

        // ============ Equivalence Partitions Tests ==============
        // TC01: Normal at a specific point on the sphere surface
        Point surfacePoint = new Point(0, 0, 1);

        // The expected normal is the normalized vector from the center to the surface point
        Vector expectedNormal = new Vector(0, 0, 1);

        assertEquals(expectedNormal, sphere.getNormal(surfacePoint), ERROR_NORMAL);
    }
}