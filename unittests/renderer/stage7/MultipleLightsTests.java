package renderer.stage7;

import static java.awt.Color.BLUE;

import geometries.impl.Sphere;
import geometries.impl.Triangle;
import lighting.AmbientLight;
import lighting.DirectionalLight;
import lighting.PointLight;
import lighting.SpotLight;
import org.junit.jupiter.api.Test;
import primitives.*;
import renderer.Camera;
import renderer.RayTracerType;
import scene.Scene;

/**
 * Test rendering images with multiple light sources (Directional, Point, Spot).
 */
class MultipleLightsTests {

    private static final int RESOLUTION = 500;

    // --- Shared Geometry Data (Vertices and Materials) ---
    private static final int SHININESS = 301;
    private static final double KD = 0.5;
    private static final Double3 KD3 = new Double3(0.2, 0.6, 0.4);
    private static final double KS = 0.5;
    private static final Double3 KS3 = new Double3(0.2, 0.4, 0.3);

    private static final Material MATERIAL = new Material().setKD(KD3).setKS(KS3).setShininess(SHININESS);
    private static final Color SPHERE_COLOR = new Color(BLUE).reduce(2);
    private static final Point SPHERE_CENTER = new Point(0, 0, -50);
    private static final double SPHERE_RADIUS = 50D;

    private static final Point[] VERTICES = {
            new Point(-110, -110, -150), // shared left-bottom
            new Point(95, 100, -150),    // shared right-top
            new Point(110, -110, -150),  // right-bottom
            new Point(-75, 78, 100)      // left-top
    };

    /**
     * Produce a picture of a sphere lighted by multiple lights (Directional, Point, Spot)
     */
    @Test
    void testSphereMultipleLights() {
        Scene scene = new Scene("Sphere Multiple Lights");
        // No ambient light to emphasize the external lights

        // As per requirement 'j': Instantiate geometry inside the test 
        Sphere sphere = new Sphere(SPHERE_CENTER, SPHERE_RADIUS);
        sphere.setEmission(SPHERE_COLOR)
                .setMaterial(new Material().setKD(KD).setKS(KS).setShininess(SHININESS));

        scene.geometries.add(sphere);

        // 1. Directional Light: Soft dark-red fill light from the left
        scene.lights.add(new DirectionalLight(new Color(80, 0, 0), new Vector(1, 0, 0)));

        // 2. Point Light: Warm orange light from top-right
        scene.lights.add(new PointLight(new Color(400, 200, 0), new Point(50, 50, 25))
                .setKc(1).setKl(0.001).setKq(0.0002));

        // 3. Spot Light: Bright cyan spotlight from bottom focusing on the center
        scene.lights.add(new SpotLight(new Color(0, 400, 400), new Point(-50, -50, 50), new Vector(1, 1, -2))
                .setKc(1).setKl(0.0001).setKq(0.00005));

        Camera.getBuilder()
                .setRayTracer(scene, RayTracerType.SIMPLE)
                .setLocation(new Point(0, 0, 1000))
                .setDirection(Point.ZERO, Vector.AXIS_Y)
                .setVpSize(150, 150)
                .setVpDistance(1000)
                .setResolution(RESOLUTION, RESOLUTION)
                .build()
                .renderImage()
                .writeToImage("multipleLightsSphere");
    }

    /**
     * Produce a picture of two triangles lighted by multiple lights (Directional, Point, Spot)
     */
    @Test
    void testTrianglesMultipleLights() {
        Scene scene = new Scene("Triangles Multiple Lights")
                .setAmbientLight(new AmbientLight(new Color(38, 38, 38)));

        // As per requirement 'j': Instantiate geometry inside the test 
        Triangle triangle1 = new Triangle(VERTICES[0], VERTICES[1], VERTICES[2]);
        triangle1.setMaterial(MATERIAL);

        Triangle triangle2 = new Triangle(VERTICES[0], VERTICES[1], VERTICES[3]);
        triangle2.setMaterial(MATERIAL);

        scene.geometries.add(triangle1, triangle2);

        // 1. Directional Light: Soft purple coming from top-right
        scene.lights.add(new DirectionalLight(new Color(80, 40, 150), new Vector(-1, -1, -1)));

        // 2. Point Light: Bright green point light near the center
        scene.lights.add(new PointLight(new Color(0, 300, 500), new Point(10, 20, -100))
                .setKc(1).setKl(0.001).setKq(0.0002));

        // 3. Spot Light: Intense red spotlight from top-left focusing on the shared edge
        scene.lights.add(new SpotLight(new Color(500, 500, 500), new Point(-50, 50, -50), new Vector(2, -1, -2))
                .setKc(1).setKl(0.001).setKq(0.0001));

        Camera.getBuilder()
                .setRayTracer(scene, RayTracerType.SIMPLE)
                .setLocation(new Point(0, 0, 1000))
                .setDirection(Point.ZERO, Vector.AXIS_Y)
                .setVpSize(200, 200)
                .setVpDistance(1000)
                .setResolution(RESOLUTION, RESOLUTION)
                .build()
                .renderImage()
                .writeToImage("multipleLightsTriangles");
    }
}