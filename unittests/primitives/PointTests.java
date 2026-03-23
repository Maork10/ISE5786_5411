package primitives;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Unit tests for class {@link Point}.
 * The tests verify all operations of a 3D point.
 */
class PointTests {

    /** Default constructor to satisfy JavaDoc generator */
    PointTests() {}

    // ================== Constants for Tests ==================

    /** Point (1, 2, 3) used in tests */
    private static final Point P1 = new Point(1, 2, 3);
    /** Point (2, 4, 6) used in tests */
    private static final Point P2 = new Point(2, 4, 6);
    /** Vector (1, 2, 3) used in tests */
    private static final Vector V1 = new Vector(1, 2, 3);

    /** Delta value for accuracy when comparing double values */
    private static final double DELTA = 1e-6;

    /** Error message for wrong point calculation */
    private static final String ERROR_CALC = "ERROR: wrong point calculation";
    /** Error message for exception not thrown */
    private static final String ERROR_NO_EXCEPTION = "ERROR: expected exception was not thrown";


    // ================== Tests ==================

    /**
     * Test method for {@link Point#add(Vector)}.
     */
    @Test
    void testAdd() {
        // ============ Equivalence Partitions Tests ==============
        // TC01: Simple addition of a vector to a point
        assertEquals(P2, P1.add(V1), ERROR_CALC);

        // =============== Boundary Values Tests ==================
        // There are no specific boundary values for add
    }

    /**
     * Test method for {@link Point#subtract(Point)}.
     */
    @Test
    void testSubtract() {
        // ============ Equivalence Partitions Tests ==============
        // TC01: Simple subtraction of a point from another point
        assertEquals(V1, P2.subtract(P1), ERROR_CALC);

        // =============== Boundary Values Tests ==================
        // TC11: Subtraction of a point from itself (should throw exception due to zero vector)
        assertThrows(IllegalArgumentException.class, () -> P1.subtract(P1), ERROR_NO_EXCEPTION);
    }

    /**
     * Test method for {@link Point#distanceSquared(Point)}.
     */
    @Test
    void testDistanceSquared() {
        // ============ Equivalence Partitions Tests ==============
        // TC01: Simple distance squared between two points
        assertEquals(14d, P1.distanceSquared(P2), DELTA, ERROR_CALC);

        // =============== Boundary Values Tests ==================
        // TC11: Distance squared between a point and itself
        assertEquals(0d, P1.distanceSquared(P1), DELTA, ERROR_CALC);
    }

    /**
     * Test method for {@link Point#distance(Point)}.
     */
    @Test
    void testDistance() {
        // ============ Equivalence Partitions Tests ==============
        // TC01: Simple distance between two points
        assertEquals(Math.sqrt(14), P1.distance(P2), DELTA, ERROR_CALC);

        // =============== Boundary Values Tests ==================
        // TC11: Distance between a point and itself
        assertEquals(0d, P1.distance(P1), DELTA, ERROR_CALC);
    }
}