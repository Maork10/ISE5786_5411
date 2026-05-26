package renderer.stage7;

import lighting.PointLight;
import org.junit.jupiter.api.Test;
import primitives.Color;
import primitives.Point;
import primitives.Vector;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Unit tests for {@link lighting.PointLight} class.
 */
class PointLightTests {

    private static final Color INTENSITY = new Color(100, 100, 100);
    private static final Point POSITION = new Point(0, 0, 10);

    // Setting attenuation factors to easily calculate expected intensity
    // kC = 1, kL = 0.1, kQ = 0.01
    private final PointLight pointLight = new PointLight(INTENSITY, POSITION)
            .setKc(1).setKl(0.1).setKq(0.01);

    /**
     * Test method for {@link lighting.PointLight#getL(primitives.Point)}.
     */
    @Test
    void testGetL() {
        // ============ Equivalence Partitions Tests ==============
        // TC01: Arbitrary point
        Point p = new Point(0, 0, 0);
        Vector expectedDir = new Vector(0, 0, -1);
        assertEquals(expectedDir, pointLight.getL(p),
                "Wrong direction to point");

        // =============== Boundary Values Tests ==================
        // TC11: Point coincides with light position
        assertThrows(IllegalArgumentException.class, () -> pointLight.getL(POSITION),
                "getL() should throw exception when point coincides with light position");
    }

    /**
     * Test method for {@link lighting.PointLight#getIntensity(primitives.Point)}.
     */
    @Test
    void testGetIntensity() {
        // ============ Equivalence Partitions Tests ==============
        // TC01: Arbitrary point with distance attenuation
        Point p = new Point(0, 0, 0);
        // Distance is 10.
        // Attenuation = 1 + 0.1*10 + 0.01*100 = 1 + 1 + 1 = 3
        // Expected intensity = 100 / 3
        Color expectedIntensity = INTENSITY.scale(1d / 3d);
        assertEquals(expectedIntensity, pointLight.getIntensity(p),
                "Wrong intensity with distance attenuation");

        // =============== Boundary Values Tests ==================
        // TC11: Point coincides with light position
        // Distance is 0, so attenuation should be exactly kC (which is 1)
        assertEquals(INTENSITY, pointLight.getIntensity(POSITION),
                "Wrong intensity when point coincides with light position");
    }
}