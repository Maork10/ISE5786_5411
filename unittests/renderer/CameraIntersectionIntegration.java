package renderer;

import geometries.api.Intersectable;
import geometries.impl.Plane;
import geometries.impl.Sphere;
import geometries.impl.Triangle;
import java.util.List;
import org.junit.jupiter.api.Test;
import primitives.Point;
import primitives.Vector;
import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Integration tests for Camera ray construction and Intersectable geometries.
 */
class CameraIntersectionIntegrationTests {

    /**
     * Helper method to count intersections between a camera's rays and a geometry.
     *
     * @param expected the expected number of total intersections
     * @param camera   the camera generating the rays
     * @param geometry the geometry to test intersections with
     * @param nX
     * @param nY
     * @param testName the name of the test (for assertion messages)
     */
    private void assertCountIntersections(int expected, Camera camera, Intersectable geometry, int nX, int nY, String testName) {
        int count = 0;


        // Loop through all pixels in the 3x3 grid
        for (int i = 0; i < nY; ++i) {
            for (int j = 0; j < nX; ++j) {
                // Construct the ray from the camera through the specific pixel
                var ray = camera.constructRay(nX, nY, j, i);

                // Calculate intersections between the generated ray and the 3D shape
                List<Point> intersections = geometry.findIntersections(ray);

                // Sum up the number of intersection points found
                if (intersections != null) {
                    count += intersections.size();
                }
            }
        }

        // Assert that the total counted intersections match the expected result [cite: 106]
        assertEquals(expected, count, "Wrong number of intersections for " + testName);
    }

    // ==============================================================================
    // Shared Cameras for all tests
    // ==============================================================================

    /**
     * Standard camera at the origin looking down the -Z axis
     */
    private final Camera camera1 = Camera.getBuilder()
            .setLocation(new Point(0, 0, 0))
            .setDirection(new Vector(0, 0, -1), new Vector(0, 1, 0))
            .setVpDistance(1)
            .setVpSize(3, 3)
            .setResolution(3, 3)
            .build();

    /**
     * Camera shifted slightly back on the Z axis (used for specific sphere scenarios)
     */
    private final Camera camera2 = Camera.getBuilder()
            .setLocation(new Point(0, 0, 0.5))
            .setDirection(new Vector(0, 0, -1), new Vector(0, 1, 0))
            .setVpDistance(1)
            .setVpSize(3, 3)
            .setResolution(3, 3)
            .build();

    // ==============================================================================
    // Test Methods
    // ==============================================================================

    /**
     * Integration tests for Camera rays intersecting with a Sphere.
     */
    @Test
    void testCameraRaySphereIntegration() {
        // TC01: Small Sphere. Only the center ray intersects the sphere (2 points).
        assertCountIntersections(2,
                camera1, new Sphere(new Point(0, 0, -3), 1),
                3, 3,
                "Sphere TC01: Small Sphere"
        );

        // TC02: Large Sphere. All 9 rays intersect the sphere twice (18 points).
        assertCountIntersections(18, camera2, new Sphere(new Point(0, 0, -2.5), 2.5), 3, 3, "Sphere TC02");

        // TC03: Medium Sphere. Some rays miss the corners. 5 rays hit twice (10 points).
        assertCountIntersections(10, camera2, new Sphere(new Point(0, 0, -2), 2), 3, 3, "Sphere TC03");

        // TC04: Camera inside the Sphere. All 9 rays hit the sphere only once from the inside (9 points).
        assertCountIntersections(9, camera2, new Sphere(new Point(0, 0, -1), 4), 3, 3, "Sphere TC04");

        // TC05: Sphere behind the Camera. No rays intersect the sphere (0 points).
        assertCountIntersections(0, camera1, new Sphere(new Point(0, 0, 1), 0.5), 3, 3, "Sphere TC05");
    }

    /**
     * Integration tests for Camera rays intersecting with a Plane.
     */
    @Test
    void testCameraRayPlaneIntegration() {
        // TC01: Plane is completely parallel to the View Plane. All 9 rays intersect.
        assertCountIntersections(9, camera1, new Plane(new Point(0, 0, -5), new Vector(0, 0, 1)), 3, 3, "Plane TC01");

        // TC02: Plane is slightly angled. All 9 rays still intersect it.
        assertCountIntersections(9, camera1, new Plane(new Point(0, 0, -5), new Vector(0, 1, 2)), 3, 3, "Plane TC02");

        // TC03: Plane is angled steeply. The bottom row of rays is parallel to the plane or diverges, so only 6 rays hit.
        assertCountIntersections(6, camera1, new Plane(new Point(0, 0, -5), new Vector(0, 1, 1)), 3, 3, "Plane TC03");
    }

    /**
     * Integration tests for Camera rays intersecting with a Triangle.
     */
    @Test
    void testCameraRayTriangleIntegration() {
        // TC01: Small triangle exactly in the middle. Only the center ray intersects.
        assertCountIntersections(1, camera1, new Triangle(
                new Point(0, 1, -2),
                new Point(1, -1, -2),
                new Point(-1, -1, -2)), 3, 3, "Triangle TC01");

        // TC02: Tall, thin triangle. The center ray and the top-middle ray intersect it.
        assertCountIntersections(2, camera1, new Triangle(
                new Point(0, 20, -2),
                new Point(1, -1, -2),
                new Point(-1, -1, -2)), 3, 3, "Triangle TC02");
    }
}