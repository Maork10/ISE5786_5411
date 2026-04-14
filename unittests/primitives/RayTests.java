package primitives;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Unit tests for class {@link Ray}.
 * The tests verify all operations of a 3D ray.
 */

class RayTests {

    /**
     * Default constructor to satisfy JavaDoc generator
     */
    RayTests() {
    }

    /**
     * Test method for {@link Ray#getPoint(double)}.
     */
    @Test
    void testGetPoint() {
        Ray ray = new Ray(new Point(1, 0, 0), new Vector(1, 0, 0));
        String errorMessage = "ERROR: getPoint() returned wrong result";

        // ============ Equivalence Partitions Tests ==============

        // TC01: Positive distance (t > 0)
        assertEquals(new Point(3, 0, 0), ray.getPoint(2), errorMessage + " for positive t");

        // TC02: Negative distance (t < 0)
        assertEquals(new Point(-1, 0, 0), ray.getPoint(-2), errorMessage + " for negative t");

        // =============== Boundary Values Tests ==================

        // TC11: Zero distance (t = 0)
        assertEquals(new Point(1, 0, 0), ray.getPoint(0), errorMessage + " for t = 0");
    }
}