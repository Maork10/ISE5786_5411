package renderer.stage7;

import lighting.DirectionalLight;
import org.junit.jupiter.api.Test;
import primitives.Color;
import primitives.Point;
import primitives.Vector;
import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Unit tests for {@link lighting.DirectionalLight} class.
 */
class DirectionalLightTests {

    private static final Color INTENSITY = new Color(100, 100, 100);
    private static final Vector DIRECTION = new Vector(0, 0, -1);
    private static final Point P = new Point(0, 0, 10);

    private final DirectionalLight dirLight = new DirectionalLight(INTENSITY, DIRECTION);

    /**
     * Test method for {@link lighting.DirectionalLight#getL(primitives.Point)}.
     */
    @Test
    void testGetL() {
        // ============ Equivalence Partitions Tests ==============
        // TC01: Arbitrary point
        assertEquals(DIRECTION.normalize(), dirLight.getL(P),
                "Wrong direction for DirectionalLight");
    }

    /**
     * Test method for {@link lighting.DirectionalLight#getIntensity(primitives.Point)}.
     */
    @Test
    void testGetIntensity() {
        // ============ Equivalence Partitions Tests ==============
        // TC01: Arbitrary point (Intensity should not attenuate)
        assertEquals(INTENSITY, dirLight.getIntensity(P),
                "Wrong intensity for DirectionalLight");
    }
}