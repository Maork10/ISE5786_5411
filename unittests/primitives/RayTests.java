package primitives;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Unit tests for class {@link Ray}.
 * The tests verify all operations of a 3D ray.
 */

class RayTests {

    /** Default constructor to satisfy JavaDoc generator */
    RayTests() {}

    /**
     * Test method for {@link Ray#getPoint(double)}.
     */
    @Test
    void testGetPoint() {
        Ray ray = new Ray(new Point(1, 0, 0), new Vector(1, 0, 0));

        // ============ Equivalence Partitions Tests ==============
        // TC01: Positive distance (t > 0)
        assertEquals(new Point(2, 0, 0), ray.getPoint(1),
                "getPoint() wrong result for positive distance");

        // TC02: Negative distance (t < 0)
        assertEquals(new Point(0, 0, 0), ray.getPoint(-1),
                "getPoint() wrong result for negative distance");

        // =============== Boundary Values Tests ==================
        // TC11: Zero distance (t = 0)
        assertEquals(new Point(1, 0, 0), ray.getPoint(0),
                "getPoint() wrong result for zero distance");
    }
}