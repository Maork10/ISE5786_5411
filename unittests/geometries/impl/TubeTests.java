package geometries.impl;

import org.junit.jupiter.api.Test;
import primitives.Point;
import primitives.Ray;
import primitives.Vector;
import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Unit tests for class {@link Tube}.
 * The tests verify the calculation of the normal vector.
 */
class TubeTests {

    /** Default constructor to satisfy JavaDoc generator */
    TubeTests() {}

    /** Error message for wrong normal calculation */
    private static final String ERROR_NORMAL = "ERROR: wrong normal calculation";

    /**
     * Test method for {@link Tube#getNormal(Point)}.
     */
    @Test
    void testGetNormal() {
        // Create a tube with radius 1, starting at (0,0,0) and going along the Z-axis
        Tube tube = new Tube( 1d, (new Ray(new Point(0, 0, 0), new Vector(0, 0, 1))));

        // ============ Equivalence Partitions Tests ==============
        // TC01: Point on the tube surface in front of the ray's origin
        // The point is at height z=2, radius 1 on the Y axis
        Point p1 = new Point(0, 1, 2);
        Vector expectedNormal1 = new Vector(0, 1, 0);
        assertEquals(expectedNormal1, tube.getNormal(p1), ERROR_NORMAL);

        // TC02: Point on the tube surface behind the ray's origin
        // The point is at height z=-2, radius 1 on the X axis
        Point p2 = new Point(1, 0, -2);
        Vector expectedNormal2 = new Vector(1, 0, 0);
        assertEquals(expectedNormal2, tube.getNormal(p2), ERROR_NORMAL);

        // =============== Boundary Values Tests ==================
        // TC11: Point on the tube surface exactly orthogonal to the ray's origin
        // The point is at height z=0, radius 1 on the Y axis
        Point p3 = new Point(0, 1, 0);
        Vector expectedNormal3 = new Vector(0, 1, 0);
        assertEquals(expectedNormal3, tube.getNormal(p3), ERROR_NORMAL);
    }
}