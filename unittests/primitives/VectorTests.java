package primitives;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests for class {@link Vector}.
 * The tests verify all operations of a 3D vector.
 */
class VectorTests {

    /** Default constructor to satisfy JavaDoc generator */
    VectorTests() {}

    // ================== Constants for Tests ==================

    /** Vector (1, 2, 3) used in tests */
    private static final Vector V1 = new Vector(1, 2, 3);
    /** Vector (-2, -4, -6) used in tests, parallel and opposite to V1 */
    private static final Vector V2 = new Vector(-2, -4, -6);
    /** Vector (0, 3, -2) used in tests, orthogonal to V1 */
    private static final Vector V3 = new Vector(0, 3, -2);

    /** Delta value for accuracy when comparing double values */
    private static final double DELTA = 1e-6;

    /** Error message for wrong calculation */
    private static final String ERROR_CALC = "ERROR: wrong vector calculation";
    /** Error message for exception not thrown */
    private static final String ERROR_NO_EXCEPTION = "ERROR: expected exception was not thrown";

    // ================== Tests ==================

    /**
     * Test method for {@link Vector#add(Vector)}.
     */
    @Test
    void testAdd() {
        // ============ Equivalence Partitions Tests ==============
        // TC01: Simple addition of two vectors
        assertEquals(new Vector(-1, -2, -3), V1.add(V2), ERROR_CALC);

        // =============== Boundary Values Tests ==================
        // TC11: Addition resulting in the zero vector
        assertThrows(IllegalArgumentException.class, () -> V1.add(new Vector(-1, -2, -3)), ERROR_NO_EXCEPTION);
    }

    /**
     * Test method for {@link Vector#subtract(Vector)}.
     */
    @Test
    void testSubtract() {
        // ============ Equivalence Partitions Tests ==============
        // TC01: Simple subtraction of two vectors
        assertEquals(new Vector(3, 6, 9), V1.subtract(V2), ERROR_CALC);

        // =============== Boundary Values Tests ==================
        // TC11: Subtraction of a vector from itself (zero vector)
        assertThrows(IllegalArgumentException.class, () -> V1.subtract(V1), ERROR_NO_EXCEPTION);
    }

    /**
     * Test method for {@link Vector#scale(double)}.
     */
    @Test
    void testScale() {
        // ============ Equivalence Partitions Tests ==============
        // TC01: Simple scaling of a vector
        assertEquals(new Vector(2, 4, 6), V1.scale(2), ERROR_CALC);

        // =============== Boundary Values Tests ==================
        // TC11: Scaling a vector by 0 (zero vector)
        assertThrows(IllegalArgumentException.class, () -> V1.scale(0), ERROR_NO_EXCEPTION);
    }

    /**
     * Test method for {@link Vector#dotProduct(Vector)}.
     */
    @Test
    void testDotProduct() {
        // ============ Equivalence Partitions Tests ==============
        // TC01: Dot product of orthogonal vectors
        assertEquals(0d, V1.dotProduct(V3), DELTA, ERROR_CALC);

        // TC02: Dot product of acute/obtuse vectors
        assertEquals(-28d, V1.dotProduct(V2), DELTA, ERROR_CALC);
    }

    /**
     * Test method for {@link Vector#crossProduct(Vector)}.
     */
    @Test
    void testCrossProduct() {
        // ============ Equivalence Partitions Tests ==============
        // TC01: Cross product of orthogonal vectors
        Vector vr = V1.crossProduct(V3);
        // Test that length of cross-product is proper (orthogonal vectors)
        assertEquals(V1.length() * V3.length(), vr.length(), DELTA, "crossProduct() wrong result length");
        // Test cross-product result orthogonality to its operands
        assertEquals(0, vr.dotProduct(V1), DELTA, "crossProduct() result is not orthogonal to 1st operand");
        assertEquals(0, vr.dotProduct(V3), DELTA, "crossProduct() result is not orthogonal to 2nd operand");

        // =============== Boundary Values Tests ==================
        // TC11: Cross product of parallel vectors
        assertThrows(IllegalArgumentException.class, () -> V1.crossProduct(V2),
                "crossProduct() for parallel vectors does not throw an exception");
    }

    /**
     * Test method for {@link Vector#lengthSquared()}.
     */
    @Test
    void testLengthSquared() {
        // ============ Equivalence Partitions Tests ==============
        // TC01: Simple length squared calculation
        assertEquals(14d, V1.lengthSquared(), DELTA, ERROR_CALC);
    }

    /**
     * Test method for {@link Vector#length()}.
     */
    @Test
    void testLength() {
        // ============ Equivalence Partitions Tests ==============
        // TC01: Simple length calculation
        assertEquals(Math.sqrt(14), V1.length(), DELTA, ERROR_CALC);
    }

    /**
     * Test method for {@link Vector#normalize()}.
     */
    @Test
    void testNormalize() {
        // ============ Equivalence Partitions Tests ==============
        // TC01: Simple normalization
        Vector v = new Vector(0, 3, 4);
        Vector n = v.normalize();

        // Test length is 1
        assertEquals(1d, n.length(), DELTA, "normalize() result is not a unit vector");

        // Test it throws exception on cross product (meaning they are parallel)
        assertThrows(IllegalArgumentException.class, () -> v.crossProduct(n),
                "normalize() result is not parallel to the original vector");

        // Test that they are in the same direction (dot product > 0)
        assertTrue(v.dotProduct(n) > 0, "normalize() result is in the opposite direction");
    }
}