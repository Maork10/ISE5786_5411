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
        Vector expectedAddResult = new Vector(-1, -2, -3);

        assertEquals(
                expectedAddResult,
                V1.add(V2),
                ERROR_CALC
        );

        // =============== Boundary Values Tests ==================
        // TC11: Addition resulting in the zero vector
        Vector oppositeToV1 = new Vector(-1, -2, -3);

        assertThrows(
                IllegalArgumentException.class,
                () -> V1.add(oppositeToV1),
                ERROR_NO_EXCEPTION
        );
    }

    /**
     * Test method for {@link Vector#subtract(Vector)}.
     */
    @Test
    void testSubtract() {
        // ============ Equivalence Partitions Tests ==============
        // TC01: Simple subtraction of two vectors
        Vector expectedSubtractResult = new Vector(3, 6, 9);

        assertEquals(
                expectedSubtractResult,
                V1.subtract(V2),
                ERROR_CALC
        );

        // =============== Boundary Values Tests ==================
        // TC11: Subtraction of a vector from itself (zero vector)
        assertThrows(
                IllegalArgumentException.class,
                () -> V1.subtract(V1),
                ERROR_NO_EXCEPTION
        );
    }

    /**
     * Test method for {@link Vector#scale(double)}.
     */
    @Test
    void testScale() {
        // ============ Equivalence Partitions Tests ==============
        // TC01: Simple scaling of a vector
        double scaleFactor = 2d;
        Vector expectedScaleResult = new Vector(2, 4, 6);

        assertEquals(
                expectedScaleResult,
                V1.scale(scaleFactor),
                ERROR_CALC
        );

        // =============== Boundary Values Tests ==================
        // TC11: Scaling a vector by 0 (zero vector)
        double zeroScaleFactor = 0d;

        assertThrows(
                IllegalArgumentException.class,
                () -> V1.scale(zeroScaleFactor),
                ERROR_NO_EXCEPTION
        );
    }

    /**
     * Test method for {@link Vector#dotProduct(Vector)}.
     */
    @Test
    void testDotProduct() {
        // ============ Equivalence Partitions Tests ==============
        // TC01: Dot product of orthogonal vectors
        double expectedOrthogonalResult = 0d;

        assertEquals(
                expectedOrthogonalResult,
                V1.dotProduct(V3),
                DELTA,
                ERROR_CALC
        );

        // TC02: Dot product of acute/obtuse vectors
        double expectedAcuteResult = -28d;

        assertEquals(
                expectedAcuteResult,
                V1.dotProduct(V2),
                DELTA,
                ERROR_CALC
        );
    }

    /**
     * Test method for {@link Vector#crossProduct(Vector)}.
     */
    @Test
    void testCrossProduct() {
        // ============ Equivalence Partitions Tests ==============
        // TC01: Cross product of orthogonal vectors
        Vector crossProductResult = V1.crossProduct(V3);
        double expectedLength = V1.length() * V3.length();
        double expectedOrthogonalDotProduct = 0d;

        // Test that length of cross-product is proper (orthogonal vectors)
        assertEquals(
                expectedLength,
                crossProductResult.length(),
                DELTA,
                "crossProduct() wrong result length"
        );

        // Test cross-product result orthogonality to its operands
        assertEquals(
                expectedOrthogonalDotProduct,
                crossProductResult.dotProduct(V1),
                DELTA,
                "crossProduct() result is not orthogonal to 1st operand"
        );

        assertEquals(
                expectedOrthogonalDotProduct,
                crossProductResult.dotProduct(V3),
                DELTA,
                "crossProduct() result is not orthogonal to 2nd operand"
        );

        // =============== Boundary Values Tests ==================
        // TC11: Cross product of parallel vectors
        assertThrows(
                IllegalArgumentException.class,
                () -> V1.crossProduct(V2),
                "crossProduct() for parallel vectors does not throw an exception"
        );
    }

    /**
     * Test method for {@link Vector#lengthSquared()}.
     */
    @Test
    void testLengthSquared() {
        // ============ Equivalence Partitions Tests ==============
        // TC01: Simple length squared calculation
        double expectedLengthSquared = 14d;

        assertEquals(
                expectedLengthSquared,
                V1.lengthSquared(),
                DELTA,
                ERROR_CALC
        );
    }

    /**
     * Test method for {@link Vector#length()}.
     */
    @Test
    void testLength() {
        // ============ Equivalence Partitions Tests ==============
        // TC01: Simple length calculation
        double expectedLength = Math.sqrt(14);

        assertEquals(
                expectedLength,
                V1.length(),
                DELTA,
                ERROR_CALC
        );
    }

    /**
     * Test method for {@link Vector#normalize()}.
     */
    @Test
    void testNormalize() {
        // ============ Equivalence Partitions Tests ==============
        // TC01: Simple normalization
        Vector vectorToNormalize = new Vector(0, 3, 4);
        Vector normalizedVector = vectorToNormalize.normalize();
        double expectedUnitLength = 1d;

        // Test length is 1
        assertEquals(
                expectedUnitLength,
                normalizedVector.length(),
                DELTA,
                "normalize() result is not a unit vector"
        );

        // Test it throws exception on cross product (meaning they are parallel)
        assertThrows(
                IllegalArgumentException.class,
                () -> vectorToNormalize.crossProduct(normalizedVector),
                "normalize() result is not parallel to the original vector"
        );

        // Test that they are in the same direction (dot product > 0)
        assertTrue(
                vectorToNormalize.dotProduct(normalizedVector) > 0,
                "normalize() result is in the opposite direction"
        );
    }
}