package geometries.impl;

import org.junit.jupiter.api.Test;
import primitives.Point;
import primitives.Ray;
import primitives.Vector;
import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Unit tests for class {@link Cylinder}.
 * The tests verify the calculation of the normal vector for the bonus part.
 */
class CylinderTests {

    /** Default constructor to satisfy JavaDoc generator */
    CylinderTests() {}

    /** Error message for wrong normal calculation */
    private static final String ERROR_NORMAL = "ERROR: wrong normal calculation";

    /**
     * Test method for {@link Cylinder#getNormal(Point)}.
     */
    @Test
    void testGetNormal() {
        // Create a cylinder with radius 1 and height 2, starting at the origin along the Z-axis
        Cylinder cylinder = new Cylinder(1d, new Ray(new Point(0, 0, 0), new Vector(0, 0, 1)), 2d);

        // ============ Equivalence Partitions Tests ==============
        // TC01: Point on the side surface of the cylinder
        Point pSide = new Point(0, 1, 1);
        assertEquals(new Vector(0, 1, 0), cylinder.getNormal(pSide), ERROR_NORMAL);

        // TC02: Point on the top base of the cylinder
        Point pTop = new Point(0, 0.5, 2);
        assertEquals(new Vector(0, 0, 1), cylinder.getNormal(pTop), ERROR_NORMAL);

        // TC03: Point on the bottom base of the cylinder
        Point pBottom = new Point(0, 0.5, 0);
        assertEquals(new Vector(0, 0, -1), cylinder.getNormal(pBottom), ERROR_NORMAL);

        // =============== Boundary Values Tests ==================
        // TC11: Point at the exact center of the top base
        Point pCenterTop = new Point(0, 0, 2);
        assertEquals(new Vector(0, 0, 1), cylinder.getNormal(pCenterTop), ERROR_NORMAL);

        // TC12: Point at the exact center of the bottom base (the ray's origin)
        Point pCenterBottom = new Point(0, 0, 0);
        assertEquals(new Vector(0, 0, -1), cylinder.getNormal(pCenterBottom), ERROR_NORMAL);

        // TC13: Point on the top edge (boundary between top base and side)
        Point pTopEdge = new Point(0, 1, 2);
        assertEquals(new Vector(0, 0, 1), cylinder.getNormal(pTopEdge), ERROR_NORMAL);

        // TC14: Point on the bottom edge (boundary between bottom base and side)
        Point pBottomEdge = new Point(0, 1, 0);
        assertEquals(new Vector(0, 0, -1), cylinder.getNormal(pBottomEdge), ERROR_NORMAL);
    }
}