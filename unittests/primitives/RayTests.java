package primitives;

import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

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
        assertEquals(
                new Point(3, 0, 0),
                ray.getPoint(2),
                errorMessage + " for positive t");

        // TC02: Negative distance (t < 0)
        assertEquals(new Point(-1, 0, 0), ray.getPoint(-2), errorMessage + " for negative t");

        // =============== Boundary Values Tests ==================

        // TC11: Zero distance (t = 0)
        assertEquals(new Point(1, 0, 0), ray.getPoint(0), errorMessage + " for t = 0");
    }

    /**
     * Test method for {@link primitives.Ray#findClosestPoint(List)}.
     */
    @Test
    void testFindClosestPoint() {
        Ray ray = new Ray(new Point(0, 0, 10), new Vector(1, 10, -100));

        Point p1 = new Point(1, 1, -100); // Farthest point
        Point p2 = new Point(-1, 1, -99);
        Point p3 = new Point(0, 2, -10);  // Closest point

        List<Point> list;

        // ============ Equivalence Partitions Tests ==============

        // TC01: The closest point is in the middle of the list
        list = List.of(p1, p3, p2);
        assertEquals(
                p3,
                ray.findClosestPoint(list),
                "The closest point should be in the middle of the list"
        );

        // =============== Boundary Values Tests ==================

        // TC11: The list is empty (returns null)
        assertNull(
                ray.findClosestPoint(null),
                "Should return null for an empty (null) list"
        );

        // TC12: The closest point is the first element in the list
        list = List.of(p3, p1, p2);
        assertEquals(
                p3,
                ray.findClosestPoint(list),
                "The closest point should be the first in the list"
        );

        // TC13: The closest point is the last element in the list
        list = List.of(p1, p2, p3);
        assertEquals(
                p3,
                ray.findClosestPoint(list),
                "The closest point should be the last in the list"
        );
    }
}