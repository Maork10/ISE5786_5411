package renderer.stage7;

import lighting.SpotLight;
import org.junit.jupiter.api.Test;
import primitives.Color;
import primitives.Point;
import primitives.Vector;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Unit tests for {@link lighting.SpotLight} class.
 */
class SpotLightTests {

    private static final Color INTENSITY = new Color(100, 100, 100);
    private static final Point POSITION = new Point(0, 0, 10);
    private static final Vector DIRECTION = new Vector(0, 0, -1);

    // kC = 1, kL = 0.1, kQ = 0.01
    private final SpotLight spotLight = (SpotLight) new SpotLight(INTENSITY, POSITION, DIRECTION)
            .setKc(1).setKl(0.1).setKq(0.01);

    /**
     * Test method for {@link lighting.SpotLight#getL(primitives.Point)}.
     */
    @Test
    void testGetL() {
        // ============ Equivalence Partitions Tests ==============
        // TC01: Point in front of the light
        Point pFront = new Point(0, 0, 0);
        assertEquals(new Vector(0, 0, -1), spotLight.getL(pFront),
                "Wrong direction for point in front");

        // TC02: Point behind the light
        Point pBehind = new Point(0, 0, 20);
        assertEquals(new Vector(0, 0, 1), spotLight.getL(pBehind),
                "Wrong direction for point behind");

        // =============== Boundary Values Tests ==================
        // TC11: Point coincides with light position
        assertThrows(IllegalArgumentException.class, () -> spotLight.getL(POSITION),
                "getL() should throw exception when point coincides with spotlight position");
    }

    /**
     * Test method for {@link lighting.SpotLight#getIntensity(primitives.Point)}.
     */
    @Test
    void testGetIntensity() {
        // ============ Equivalence Partitions Tests ==============
        // TC01: Point inside the spotlight beam (in front)
        Point pFront = new Point(0, 0, 0);
        // Distance is 10. Attenuation = 3. dirL = 1.0 (0 degrees)
        Color expectedIntensity = INTENSITY.scale(1d / 3d);
        assertEquals(expectedIntensity, spotLight.getIntensity(pFront),
                "Wrong intensity for point in front");

        // TC02: Point behind the spotlight
        Point pBehind = new Point(0, 0, 20);
        assertEquals(Color.BLACK, spotLight.getIntensity(pBehind),
                "Intensity should be BLACK for point behind spotlight");

        // =============== Boundary Values Tests ==================
        // TC11: Point at exactly 90 degrees to spotlight direction
        Point p90 = new Point(10, 0, 10);
        assertEquals(Color.BLACK, spotLight.getIntensity(p90),
                "Intensity should be BLACK for point at 90 degrees");
    }
}